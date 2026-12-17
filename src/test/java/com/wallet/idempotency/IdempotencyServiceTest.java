
package com.wallet.idempotency;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IdempotencyServiceTest {

    @Mock
    private IdempotencyRecordRepository repository;

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private IdempotencyRecord record;

    private final Map<String, Object> responseBody =
            Map.of("message", "Deposit successful");

    @InjectMocks
    private IdempotencyService idempotencyService;

    private final UUID userId = UUID.randomUUID();

    private final String key = "deposit-test-001";

    private final String requestHash = "abc123";

    // Test 1: New key should execute the operation.
    @Test
    void shouldExecuteOperationForNewKey() {

        when(repository.tryCreateRecord(
                userId, "DEPOSIT", key, requestHash
        )).thenReturn(1);

        when(repository.findByUserIdAndOperationAndIdempotencyKey(
                userId, IdempotencyOperation.DEPOSIT, key
        )).thenReturn(Optional.of(record));

        when(objectMapper.convertValue(
                "Deposit successful", Map.class
        )).thenReturn(responseBody);

        String result = idempotencyService.execute(
                userId,
                IdempotencyOperation.DEPOSIT,
                key,
                requestHash,
                200,
                String.class,
                () -> "Deposit successful"
        );

        assertEquals("Deposit successful", result);

        verify(record).complete(200, responseBody);
        verify(repository).save(record);
    }

    // Test 2: Same key and same request should replay the response.
    @Test
    void shouldReturnStoredResponseForDuplicateRequest() {

        when(repository.tryCreateRecord(
                userId, "DEPOSIT", key, requestHash
        )).thenReturn(0);

        when(repository.findByUserIdAndOperationAndIdempotencyKey(
                userId, IdempotencyOperation.DEPOSIT, key
        )).thenReturn(Optional.of(record));

        when(record.getRequestHash()).thenReturn(requestHash);

        when(record.getStatus())
                .thenReturn(IdempotencyStatus.COMPLETED);

        when(record.getResponseBody()).thenReturn(responseBody);

        when(objectMapper.convertValue(
                responseBody, String.class
        )).thenReturn("Deposit successful");

        String result = idempotencyService.execute(
                userId,
                IdempotencyOperation.DEPOSIT,
                key,
                requestHash,
                200,
                String.class,
                () -> {
                    fail("Business operation must not execute again");
                    return null;
                }
        );

        assertEquals("Deposit successful", result);

        verify(repository, never()).save(any());
    }

    // Test 3: Same key with a different request should return HTTP 409.
    @Test
    void shouldRejectDifferentRequestWithSameKey() {

        when(repository.tryCreateRecord(
                userId, "DEPOSIT", key, requestHash
        )).thenReturn(0);

        when(repository.findByUserIdAndOperationAndIdempotencyKey(
                userId, IdempotencyOperation.DEPOSIT, key
        )).thenReturn(Optional.of(record));

        when(record.getRequestHash()).thenReturn("different-hash");

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> idempotencyService.execute(
                        userId,
                        IdempotencyOperation.DEPOSIT,
                        key,
                        requestHash,
                        200,
                        String.class,
                        () -> "Should not execute"
                )
        );

        assertEquals(409, exception.getStatusCode().value());
    }

    // Test 4: An IN_PROGRESS request should not be replayed.
    @Test
    void shouldRejectRequestWhenExistingRecordIsInProgress() {

        when(repository.tryCreateRecord(
                userId, "DEPOSIT", key, requestHash
        )).thenReturn(0);

        when(repository.findByUserIdAndOperationAndIdempotencyKey(
                userId, IdempotencyOperation.DEPOSIT, key
        )).thenReturn(Optional.of(record));

        when(record.getRequestHash()).thenReturn(requestHash);

        when(record.getStatus())
                .thenReturn(IdempotencyStatus.IN_PROGRESS);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> idempotencyService.execute(
                        userId,
                        IdempotencyOperation.DEPOSIT,
                        key,
                        requestHash,
                        200,
                        String.class,
                        () -> "Should not execute"
                )
        );

        assertEquals(409, exception.getStatusCode().value());
    }

    // Test 5: If the business operation fails, response must not be saved.
    @Test
    void shouldNotSaveResponseWhenBusinessOperationFails() {

        when(repository.tryCreateRecord(
                userId, "DEPOSIT", key, requestHash
        )).thenReturn(1);

        when(repository.findByUserIdAndOperationAndIdempotencyKey(
                userId, IdempotencyOperation.DEPOSIT, key
        )).thenReturn(Optional.of(record));

        assertThrows(
                IllegalStateException.class,
                () -> idempotencyService.execute(
                        userId,
                        IdempotencyOperation.DEPOSIT,
                        key,
                        requestHash,
                        200,
                        String.class,
                        () -> {
                            throw new IllegalStateException(
                                    "Wallet operation failed"
                            );
                        }
                )
        );

        verify(repository, never()).save(any());
        verifyNoInteractions(objectMapper);
    }
}
