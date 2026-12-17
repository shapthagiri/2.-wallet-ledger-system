
package com.wallet.idempotency;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.Map;

@Service
public class IdempotencyService {

    private final IdempotencyRecordRepository repository;
    private final ObjectMapper objectMapper;

    public IdempotencyService(
            IdempotencyRecordRepository repository,
            ObjectMapper objectMapper) {

        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public <T> T execute(
            UUID userId,
            IdempotencyOperation operation,
            String idempotencyKey,
            String requestHash,
            int responseStatus,
            Class<T> responseType,
            Supplier<T> action) {

        // Step 1: Try to claim this idempotency key.
        int inserted = repository.tryCreateRecord(
                userId,
                operation.name(),
                idempotencyKey,
                requestHash
        );

        // Step 2: This request successfully claimed the key.
        if (inserted == 1) {

            IdempotencyRecord record = repository
                    .findByUserIdAndOperationAndIdempotencyKey(
                            userId,
                            operation,
                            idempotencyKey
                    )
                    .orElseThrow(() -> new IllegalStateException(
                            "Idempotency record was not created"
                    ));

            // Execute the actual business operation.
            T response = action.get();

            // Convert the response into JSON.
            @SuppressWarnings("unchecked")
            Map<String, Object> responseBody =
                    (Map<String, Object>) objectMapper.convertValue(
                            response,
                            Map.class
                    );
            // Save the original response.
            record.complete(responseStatus, responseBody);

            repository.save(record);

            return response;
        }

        // Step 3: The key already exists. Retrieve its record.
        IdempotencyRecord existingRecord = repository
                .findByUserIdAndOperationAndIdempotencyKey(
                        userId,
                        operation,
                        idempotencyKey
                )
                .orElseThrow(() -> new IllegalStateException(
                        "Existing idempotency record could not be found"
                ));

        // Step 4: Check whether the request body is identical.
        boolean sameRequest = MessageDigest.isEqual(
                existingRecord.getRequestHash()
                        .getBytes(StandardCharsets.US_ASCII),
                requestHash.getBytes(StandardCharsets.US_ASCII)
        );

        if (!sameRequest) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Idempotency key was already used with a different request"
            );
        }

        // Step 5: Only completed requests can be replayed.
        if (existingRecord.getStatus() != IdempotencyStatus.COMPLETED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A request with this idempotency key is still in progress"
            );
        }

        // Step 6: Reconstruct the original response.
        return objectMapper.convertValue(
                existingRecord.getResponseBody(),
                responseType
        );
    }
}
