package com.asdp.dashboard.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when a client reuses an AIF-Idempotency-Key with a request body that
 * does not match the original request the key was first used with. Mirrors
 * the well-known Stripe-style idempotency contract: same key + same body =
 * safe replay; same key + different body = reject, don't guess.
 */
public class IdempotencyConflictException extends ApiException {

    public IdempotencyConflictException(String idempotencyKey) {
        super(HttpStatus.CONFLICT, "IDEMPOTENCY_KEY_REUSED",
                "AIF-Idempotency-Key '" + idempotencyKey
                        + "' was already used with a different request body");
    }
}
