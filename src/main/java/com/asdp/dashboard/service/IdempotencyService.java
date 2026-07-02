package com.asdp.dashboard.service;

import com.asdp.dashboard.config.AifProperties;
import com.asdp.dashboard.entity.IdempotencyRecord;
import com.asdp.dashboard.repository.IdempotencyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.Optional;

/**
 * Backs AIF-Idempotency-Key handling with the (real, Oracle) T_IDEMPOTENCY_KEY
 * table - see IdempotencyInterceptor for the request-handling side of this.
 */
@Service
public class IdempotencyService {

    private final IdempotencyRepository repository;
    private final AifProperties aifProperties;

    public IdempotencyService(IdempotencyRepository repository, AifProperties aifProperties) {
        this.repository = repository;
        this.aifProperties = aifProperties;
    }

    public Optional<IdempotencyRecord> find(String clientId, String idempotencyKey) {
        return repository.findByClientIdAndIdempotencyKey(clientId, idempotencyKey);
    }

    public String hash(String requestBody) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(requestBody.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available on this JVM", e);
        }
    }

    @Transactional
    public void record(String clientId, String idempotencyKey, String requestHash, int responseStatus, String responseBody) {
        IdempotencyRecord record = new IdempotencyRecord();
        record.setClientId(clientId);
        record.setIdempotencyKey(idempotencyKey);
        record.setRequestHash(requestHash);
        record.setResponseStatus(responseStatus);
        record.setResponseBody(responseBody);
        record.setExpiresDate(OffsetDateTime.now().plusHours(aifProperties.getIdempotency().getTtlHours()));
        repository.save(record);
    }
}
