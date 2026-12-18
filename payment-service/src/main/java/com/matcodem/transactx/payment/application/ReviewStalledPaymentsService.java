package com.matcodem.transactx.payment.application;

import java.util.List;
import com.matcodem.transactx.payment.domain.model.StalledPaymentCriteria;
import com.matcodem.transactx.payment.domain.port.in.ReviewStalledPaymentsUseCase;
import com.matcodem.transactx.payment.domain.port.out.StalledPaymentReader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewStalledPaymentsService implements ReviewStalledPaymentsUseCase {
    private final StalledPaymentReader reader;

    public ReviewStalledPaymentsService(StalledPaymentReader reader) {
        this.reader = reader;
    }

    @Override
    @Transactional(readOnly = true)
    public ReviewResult review(StalledPaymentCriteria criteria) {
        var rows = reader.findStalled(criteria.cutoff(), criteria.limit() + 1);
        boolean truncated = rows.size() > criteria.limit();
        return new ReviewResult(criteria.cutoff(),
                List.copyOf(rows.subList(0, Math.min(rows.size(), criteria.limit()))), truncated);
    }
}
