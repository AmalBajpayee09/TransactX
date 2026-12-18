package com.matcodem.transactx.payment.domain.port.in;

import java.time.Instant;
import java.util.List;
import com.matcodem.transactx.payment.domain.model.PaymentStatus;
import com.matcodem.transactx.payment.domain.model.StalledPaymentCriteria;

public interface ReviewStalledPaymentsUseCase {
    ReviewResult review(StalledPaymentCriteria criteria);

    record StalledPayment(String id, PaymentStatus status, Instant updatedAt) {}
    record ReviewResult(Instant cutoff, List<StalledPayment> payments, boolean truncated) {}
}
