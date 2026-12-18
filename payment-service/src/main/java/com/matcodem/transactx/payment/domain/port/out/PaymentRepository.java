package com.matcodem.transactx.payment.domain.port.out;

import java.util.List;
import java.util.Optional;

import com.matcodem.transactx.payment.domain.model.IdempotencyKey;
import com.matcodem.transactx.payment.domain.model.Payment;
import com.matcodem.transactx.payment.domain.model.PaymentId;

public interface PaymentRepository {

	Payment save(Payment payment);

	/** Serialize submissions for the same key until the current DB transaction ends. */
	void lockIdempotencyKey(IdempotencyKey key);

	Optional<Payment> findById(PaymentId paymentId);

	Optional<Payment> findByIdString(String paymentId);

	Optional<Payment> findByIdempotencyKey(IdempotencyKey key);

	List<Payment> findBySourceAccountId(String accountId);

	List<Payment> findByTargetAccountId(String accountId);
}
