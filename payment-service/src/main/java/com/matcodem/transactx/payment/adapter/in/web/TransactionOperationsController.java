package com.matcodem.transactx.payment.adapter.in.web;

import java.time.Instant;
import com.matcodem.transactx.payment.domain.model.StalledPaymentCriteria;
import com.matcodem.transactx.payment.domain.port.in.ReviewStalledPaymentsUseCase;
import com.matcodem.transactx.payment.domain.port.in.ReviewStalledPaymentsUseCase.ReviewResult;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Read-only operational visibility; no automatic retry or balance mutation. */
@RestController
@RequestMapping("/api/v1/payments/operations")
public class TransactionOperationsController {
    private final ReviewStalledPaymentsUseCase review;

    public TransactionOperationsController(ReviewStalledPaymentsUseCase review) {
        this.review = review;
    }

    @GetMapping("/stalled")
    @PreAuthorize("hasRole('ADMIN')")
    public ReviewResult stalled(@RequestParam(defaultValue = "15") int olderThanMinutes,
                                @RequestParam(defaultValue = "50") int limit) {
        return review.review(StalledPaymentCriteria.from(Instant.now(), olderThanMinutes, limit));
    }
}
