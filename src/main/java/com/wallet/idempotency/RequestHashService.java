
package com.wallet.idempotency;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Service
public class RequestHashService {

    public String generateHash(String requestBody) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = digest.digest(
                    requestBody.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hashBytes);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is unavailable",
                    exception
            );
        }
    }

    public String generateHash(
            Object request,
            tools.jackson.databind.ObjectMapper objectMapper
    ) {
        try {
            String requestJson = objectMapper.writeValueAsString(request);
            return generateHash(requestJson);
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to serialize request for hashing",
                    exception
            );
        }
    }
}
