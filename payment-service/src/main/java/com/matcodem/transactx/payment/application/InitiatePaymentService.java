package com.matcodem.transactx.payment.application;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import com.matcodem.transactx.payment.domain.model.PaymentReplayPolicy;

import com.matcodem.transactx.payment.domain.event.DomainEvent;
import com.matcodem.transactx.payment.domain.model.Payment;
import com.matcodem.transactx.payment.domain.port.in.InitiatePaymentUseCase;
import com.matcodem.transactx.payment.domain.port.out.AccountServiceClient;
import com.matcodem.transactx.payment.domain.port.out.OutboxEventPublisher;
import com.matcodem.transactx.payment.domain.port.out.PaymentRepository;

import io.micrometer.core.annotation.Timed;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Initiates payments and writes an outbox event in the same database transaction.
 * A transaction-scoped PostgreSQL advisory lock serializes matching keys across
 * replicas. The unique constraint remains the final database invariant.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InitiatePaymentService implements InitiatePaymentUseCase {

	private final PaymentRepository paymentRepository;
	private final AccountServiceClient accountServiceClient;
	private final OutboxEventPublisher outboxEventPublisher;
	private final MeterRegistry meterRegistry;

	@Override
	@Transactional(isolation = Isolation.READ_COMMITTED)
	@Timed(value = "payment.initiate", description = "Time to initiate a payment")
	public InitiationResult initiatePayment(InitiatePaymentCommand command) {

        paymentRepository.lockIdempotencyKey(command.idempotencyKey());

		// Fast-path idempotency: same key seen before -> return existing result
		var existing = paymentRepository.findByIdempotencyKey(command.idempotencyKey());
		if (existing.isPresent()) {
			PaymentReplayPolicy.requireSameRequest(existing.get(), command.initiatedBy(),
                    command.sourceAccountId(), command.targetAccountId(),
                    command.amount(), command.type());
            log.info("Idempotent replay for payment {}", existing.get().getId());
			meterRegistry.counter("payment.idempotent.hits").increment();
			return new InitiationResult(existing.get(), false);
		}

		// Pre-flight: fail fast if source account is not active.
		// Prevents creating a PENDING payment that will 100% fail during processing
		// (spares fraud service, lock service, and account service from wasted work).
		AccountServiceClient.AccountInfo sourceInfo =
				accountServiceClient.getAccountInfo(command.sourceAccountId());
		if (!sourceInfo.active()) {
			throw new IllegalStateException(
					"Source account is not active: " + command.sourceAccountId());
		}

		Payment payment = Payment.initiate(
				command.idempotencyKey(),
				command.sourceAccountId(),
				command.targetAccountId(),
				command.amount(),
				command.type(),
				command.initiatedBy()
		);

		// Pull domain events BEFORE save - the aggregate has events from initiate().
		// Some repository implementations return a new object instance (e.g. after
		// mapping to/from JPA entity), which would have an empty events list.
		// Pulling before save ensures we capture the PaymentInitiatedEvent.
		List<DomainEvent> events = payment.pullDomainEvents();

		Payment saved = paymentRepository.save(payment);

		// Publish to outbox in same transaction - atomically with the payment INSERT.
		events.forEach(event -> outboxEventPublisher.publish(event, "Payment"));

		log.info("Payment initiated: id={} type={}", saved.getId(), saved.getType());
		meterRegistry.counter("payment.initiated", "type", command.type().name()).increment();

		return new InitiationResult(saved, true);
	}
}
