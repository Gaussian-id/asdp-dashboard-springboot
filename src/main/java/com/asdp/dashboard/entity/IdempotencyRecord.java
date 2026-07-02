package com.asdp.dashboard.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.OffsetDateTime;

/** Maps the T_IDEMPOTENCY_KEY table created by V1__create_idempotency_key_table.sql. */
@Entity
@Table(name = "T_IDEMPOTENCY_KEY",
        uniqueConstraints = @UniqueConstraint(columnNames = {"CLIENT_ID", "IDEMPOTENCY_KEY"}))
public class IdempotencyRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IDEMPOTENCY_ID")
    private Long idempotencyId;

    @Column(name = "CLIENT_ID", nullable = false, length = 100)
    private String clientId;

    @Column(name = "IDEMPOTENCY_KEY", nullable = false, length = 200)
    private String idempotencyKey;

    @Column(name = "REQUEST_HASH", nullable = false, length = 64)
    private String requestHash;

    @Column(name = "RESPONSE_STATUS", nullable = false)
    private Integer responseStatus;

    @Lob
    @Column(name = "RESPONSE_BODY")
    private String responseBody;

    @Column(name = "CREATED_DATE")
    private OffsetDateTime createdDate;

    @Column(name = "EXPIRES_DATE", nullable = false)
    private OffsetDateTime expiresDate;

    @PrePersist
    void prePersist() {
        if (createdDate == null) {
            createdDate = OffsetDateTime.now();
        }
    }

    public Long getIdempotencyId() {
        return idempotencyId;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }

    public String getRequestHash() {
        return requestHash;
    }

    public void setRequestHash(String requestHash) {
        this.requestHash = requestHash;
    }

    public Integer getResponseStatus() {
        return responseStatus;
    }

    public void setResponseStatus(Integer responseStatus) {
        this.responseStatus = responseStatus;
    }

    public String getResponseBody() {
        return responseBody;
    }

    public void setResponseBody(String responseBody) {
        this.responseBody = responseBody;
    }

    public OffsetDateTime getExpiresDate() {
        return expiresDate;
    }

    public void setExpiresDate(OffsetDateTime expiresDate) {
        this.expiresDate = expiresDate;
    }
}
