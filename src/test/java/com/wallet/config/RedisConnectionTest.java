
package com.wallet.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class RedisConnectionTest {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Test
    void shouldWriteAndReadValueFromRedis() {

        String key = "wallet-ledger:test:" + UUID.randomUUID();

        // Write a temporary value into Redis.
        redisTemplate.opsForValue()
                .set(key, "Redis Connected", Duration.ofMinutes(1));

        // Read the value back from Redis.
        String result = redisTemplate.opsForValue().get(key);

        // Verify the result.
        assertEquals("Redis Connected", result);

        // Clean up the temporary key.
        redisTemplate.delete(key);
    }
}
