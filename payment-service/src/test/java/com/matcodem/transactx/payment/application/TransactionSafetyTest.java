package com.matcodem.transactx.payment.application;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import com.matcodem.transactx.payment.domain.model.*;
import com.matcodem.transactx.payment.domain.port.in.ReviewStalledPaymentsUseCase.StalledPayment;
import com.matcodem.transactx.payment.domain.port.out.StalledPaymentReader;

class TransactionSafetyTest {
    @Test
    void replayPolicyRejectsDifferentPayloadAndOwner() {
        var original = Payment.initiate(IdempotencyKey.of("key"), "a", "b",
                Money.of("10", Currency.PLN), PaymentType.INTERNAL_TRANSFER, "user-1");
        assertDoesNotThrow(() -> PaymentReplayPolicy.requireSameRequest(original, "user-1",
                "a", "b", Money.of("10.00", Currency.PLN), PaymentType.INTERNAL_TRANSFER));
        assertThrows(IdempotencyConflictException.class, () -> PaymentReplayPolicy.requireSameRequest(
                original, "user-1", "a", "b", Money.of("20", Currency.PLN), PaymentType.INTERNAL_TRANSFER));
        assertThrows(IdempotencyConflictException.class, () -> PaymentReplayPolicy.requireSameRequest(
                original, "user-2", "a", "b", Money.of("10", Currency.PLN), PaymentType.INTERNAL_TRANSFER));
    }

    @Test
    void reviewReportsTruncationWithoutReturningOverflow() {
        var now = Instant.parse("2026-01-01T12:00:00Z");
        var criteria = StalledPaymentCriteria.from(now, 15, 1);
        var first = new StalledPayment("a", PaymentStatus.PENDING, now.minusSeconds(1200));
        var second = new StalledPayment("b", PaymentStatus.PROCESSING, now.minusSeconds(1000));
        StalledPaymentReader reader = (cutoff, maxRows) -> {
            assertEquals(now.minusSeconds(900), cutoff);
            assertEquals(2, maxRows);
            return List.of(first, second);
        };
        var result = new ReviewStalledPaymentsService(reader).review(criteria);
        assertTrue(result.truncated());
        assertEquals(List.of(first), result.payments());
    }

    @Test
    void reviewEmptyResultAndInvalidParameters() {
        var criteria = StalledPaymentCriteria.from(Instant.EPOCH, 15, 50);
        var result = new ReviewStalledPaymentsService((cutoff, maxRows) -> List.of()).review(criteria);
        assertTrue(result.payments().isEmpty());
        assertFalse(result.truncated());
        assertThrows(IllegalArgumentException.class, () -> StalledPaymentCriteria.from(Instant.EPOCH, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> StalledPaymentCriteria.from(Instant.EPOCH, 15, 201));
    }
}
