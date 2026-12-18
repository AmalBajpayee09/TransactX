package com.matcodem.transactx.payment.domain.model;

import java.time.Instant;

/** Bounded, deterministic parameters for the operations review queue. */
public record StalledPaymentCriteria(Instant cutoff, int limit) {

    public StalledPaymentCriteria {
        if (cutoff == null || limit < 1 || limit > 200) {
            throw new IllegalArgumentException("limit must be between 1 and 200");
        }
    }

    public static StalledPaymentCriteria from(Instant now, int olderThanMinutes, int limit) {
        if (olderThanMinutes < 1 || olderThanMinutes > 10080) {
            throw new IllegalArgumentException("olderThanMinutes must be between 1 and 10080");
        }
        return new StalledPaymentCriteria(now.minusSeconds(olderThanMinutes * 60L), limit);
    }
}
