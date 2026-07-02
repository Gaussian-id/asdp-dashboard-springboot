-- =============================================================================
-- Idempotency store for the Spring Boot dashboard backend.
-- Deliberately a real Oracle table (not an in-memory cache) so idempotent
-- replay survives service restarts - that durability is the whole point of
-- demonstrating idempotency as a backend best practice.
-- =============================================================================

CREATE TABLE T_IDEMPOTENCY_KEY (
  IDEMPOTENCY_ID   NUMBER        GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  CLIENT_ID        VARCHAR2(100) NOT NULL,
  IDEMPOTENCY_KEY  VARCHAR2(200) NOT NULL,
  REQUEST_HASH     VARCHAR2(64)  NOT NULL,
  RESPONSE_STATUS  NUMBER(3)     NOT NULL,
  RESPONSE_BODY    CLOB,
  CREATED_DATE     TIMESTAMP WITH LOCAL TIME ZONE DEFAULT SYSTIMESTAMP,
  EXPIRES_DATE     TIMESTAMP WITH LOCAL TIME ZONE NOT NULL,
  CONSTRAINT UQ_IDEMPOTENCY_CLIENT_KEY UNIQUE (CLIENT_ID, IDEMPOTENCY_KEY)
);

CREATE INDEX IDX_IDEMPOTENCY_EXPIRES ON T_IDEMPOTENCY_KEY(EXPIRES_DATE);
