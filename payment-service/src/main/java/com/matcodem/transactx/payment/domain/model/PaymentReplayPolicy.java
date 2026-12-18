package com.matcodem.transactx.payment.domain.model;

/** Validates a replay against the immutable, normalized original payment. */
public final class PaymentReplayPolicy {
    private PaymentReplayPolicy() {}

    public static void requireSameRequest(Payment original, String subject,
                                          String source, String target, Money amount,
                                          PaymentType type) {
        if (!original.getInitiatedBy().equals(subject)
                || !original.getSourceAccountId().equals(source)
                || !original.getTargetAccountId().equals(target)
                || !original.getAmount().equals(amount)
                || original.getType() != type) {
            // Generic error: do not reveal the previous payment or its owner.
            throw new IdempotencyConflictException();
        }
    }
}
