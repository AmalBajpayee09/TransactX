package com.matcodem.transactx.payment.adapter.out.persistence;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

import com.matcodem.transactx.payment.domain.model.PaymentStatus;
import com.matcodem.transactx.payment.domain.port.in.ReviewStalledPaymentsUseCase.StalledPayment;
import com.matcodem.transactx.payment.domain.port.out.StalledPaymentReader;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class StalledPaymentJdbcReader implements StalledPaymentReader {
    private final JdbcTemplate jdbc;

    public StalledPaymentJdbcReader(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<StalledPayment> findStalled(Instant cutoff, int maxRows) {
        return jdbc.query("""
                SELECT id, status, updated_at
                FROM payments
                WHERE status IN ('PENDING', 'PROCESSING') AND updated_at <= ?
                ORDER BY updated_at ASC, id ASC
                LIMIT ?
                """,
                (rs, row) -> new StalledPayment(
                        rs.getString("id"),
                        PaymentStatus.valueOf(rs.getString("status")),
                        rs.getTimestamp("updated_at").toInstant()),
                Timestamp.from(cutoff), maxRows);
    }
}
