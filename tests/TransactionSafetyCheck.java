import java.time.Instant;
import com.matcodem.transactx.payment.domain.model.*;

/** Dependency-free regression check for the new domain-level policies. */
public class TransactionSafetyCheck {
    private static int checks = 0;

    public static void main(String[] args) {
        Payment p = Payment.initiate(IdempotencyKey.of("request-123"), "source", "target",
                Money.of("42.00", Currency.PLN), PaymentType.INTERNAL_TRANSFER, "alice");

        PaymentReplayPolicy.requireSameRequest(p, "alice", "source", "target",
                Money.of("42.0", Currency.PLN), PaymentType.INTERNAL_TRANSFER);
        checks++;
        expect(IdempotencyConflictException.class, () -> replay(p,"bob","source","target","42",Currency.PLN,PaymentType.INTERNAL_TRANSFER));
        expect(IdempotencyConflictException.class, () -> replay(p,"alice","other","target","42",Currency.PLN,PaymentType.INTERNAL_TRANSFER));
        expect(IdempotencyConflictException.class, () -> replay(p,"alice","source","other","42",Currency.PLN,PaymentType.INTERNAL_TRANSFER));
        expect(IdempotencyConflictException.class, () -> replay(p,"alice","source","target","43",Currency.PLN,PaymentType.INTERNAL_TRANSFER));
        expect(IdempotencyConflictException.class, () -> replay(p,"alice","source","target","42",Currency.EUR,PaymentType.INTERNAL_TRANSFER));
        expect(IdempotencyConflictException.class, () -> replay(p,"alice","source","target","42",Currency.PLN,PaymentType.BILL_PAYMENT));

        p.startProcessing(); p.complete();
        replay(p,"alice","source","target","42",Currency.PLN,PaymentType.INTERNAL_TRANSFER);
        check(p.getStatus() == PaymentStatus.COMPLETED, "replay must not change state");

        Instant now = Instant.parse("2026-01-01T12:00:00Z");
        var c = StalledPaymentCriteria.from(now, 15, 50);
        check(c.cutoff().equals(Instant.parse("2026-01-01T11:45:00Z")) && c.limit() == 50, "cutoff and limit");
        check(StalledPaymentCriteria.from(now,10080,200).limit() == 200,"maximum accepted");
        expect(IllegalArgumentException.class, () -> StalledPaymentCriteria.from(now,0,10));
        expect(IllegalArgumentException.class, () -> StalledPaymentCriteria.from(now,10081,10));
        expect(IllegalArgumentException.class, () -> StalledPaymentCriteria.from(now,15,0));
        expect(IllegalArgumentException.class, () -> StalledPaymentCriteria.from(now,15,201));

        System.out.println("TransactX domain regression checks passed: " + checks);
    }

    private static void replay(Payment payment,String who,String source,String target,String amount,Currency currency,PaymentType type) {
        PaymentReplayPolicy.requireSameRequest(payment,who,source,target,Money.of(amount,currency),type);
    }
    private static void expect(Class<? extends Throwable> type,Runnable work) {
        try { work.run(); }
        catch (Throwable e) {
            if (!type.isInstance(e)) throw new AssertionError("Unexpected exception", e);
            checks++; return;
        }
        throw new AssertionError("Expected " + type.getSimpleName());
    }
    private static void check(boolean condition, String label) {
        if (!condition) throw new AssertionError(label);
        checks++;
    }
}
