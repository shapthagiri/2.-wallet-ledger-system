
package com.wallet.idempotency;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface IdempotencyRecordRepository
        extends JpaRepository<IdempotencyRecord, UUID> {

    Optional<IdempotencyRecord> findByUserIdAndOperationAndIdempotencyKey(
            UUID userId,
            IdempotencyOperation operation,
            String idempotencyKey
    );


    @Modifying  //tells Spring that this query changes database records through an INSERT.
    @Query(value = """
    INSERT INTO idempotency_records (
        user_id,
        operation,
        idempotency_key,
        request_hash,
        status
    )
    VALUES (
        :userId,
        :operation,
        :idempotencyKey,
        :requestHash,
        'IN_PROGRESS'
    )
    ON CONFLICT (user_id, operation, idempotency_key)
    DO NOTHING
    """, nativeQuery = true)
    int tryCreateRecord(
            @Param("userId") UUID userId,
            @Param("operation") String operation,
            @Param("idempotencyKey") String idempotencyKey,
            @Param("requestHash") String requestHash
    );

}
