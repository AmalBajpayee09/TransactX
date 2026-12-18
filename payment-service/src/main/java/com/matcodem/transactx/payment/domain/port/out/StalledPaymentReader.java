package com.matcodem.transactx.payment.domain.port.out;

import java.time.Instant;
import java.util.List;
import com.matcodem.transactx.payment.domain.port.in.ReviewStalledPaymentsUseCase.StalledPayment;

public interface StalledPaymentReader {
    List<StalledPayment> findStalled(Instant cutoff, int maxRows);
}
