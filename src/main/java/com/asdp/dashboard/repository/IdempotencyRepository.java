package com.asdp.dashboard.repository;

import com.asdp.dashboard.entity.IdempotencyRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IdempotencyRepository extends JpaRepository<IdempotencyRecord, Long> {
    Optional<IdempotencyRecord> findByClientIdAndIdempotencyKey(String clientId, String idempotencyKey);
}
