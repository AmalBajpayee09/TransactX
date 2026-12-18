package com.matcodem.transactx.payment.domain.model;

/** A used request key cannot identify a different payment or another principal. */
public final class IdempotencyConflictException extends RuntimeException {
    public IdempotencyConflictException() {
        super("The idempotency key was already used for a different request.");
    }
}
