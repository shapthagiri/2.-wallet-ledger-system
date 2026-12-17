
package com.wallet.idempotency;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RequestHashServiceTest {

    private final RequestHashService hashService =
            new RequestHashService();

    @Test
    void sameRequestShouldGenerateSameHash() {

        String request = """
                {"amount":500,"description":"Savings"}
                """;

        String firstHash =
                hashService.generateHash(request);

        String secondHash =
                hashService.generateHash(request);

        assertEquals(firstHash, secondHash);
    }

    @Test
    void differentRequestsShouldGenerateDifferentHashes() {

        String firstRequest =
                "{\"amount\":500,\"description\":\"Savings\"}";

        String secondRequest =
                "{\"amount\":1000,\"description\":\"Savings\"}";

        String firstHash =
                hashService.generateHash(firstRequest);

        String secondHash =
                hashService.generateHash(secondRequest);

        assertNotEquals(firstHash, secondHash);
    }

    @Test
    void generatedHashShouldContain64Characters() {

        String hash =
                hashService.generateHash("Hello Wallet");

        assertEquals(64, hash.length());
    }
}
