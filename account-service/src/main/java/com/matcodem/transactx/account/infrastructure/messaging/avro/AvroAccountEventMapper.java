package com.matcodem.transactx.account.infrastructure.messaging.avro;

import org.apache.avro.specific.SpecificRecord;
import org.springframework.stereotype.Component;

import com.matcodem.transactx.account.domain.event.AccountCreatedEvent;
import com.matcodem.transactx.account.domain.event.AccountCreditedEvent;
import com.matcodem.transactx.account.domain.event.AccountDebitedEvent;
import com.matcodem.transactx.account.domain.event.AccountFrozenEvent;
import com.matcodem.transactx.account.domain.event.DomainEvent;

@Component
public class AvroAccountEventMapper {

	public SpecificRecord toAvro(DomainEvent event) {
		return switch (event) {
			case AccountCreatedEvent e -> toAvro(e);
			case AccountDebitedEvent e -> toAvro(e);
			case AccountCreditedEvent e -> toAvro(e);
			case AccountFrozenEvent e -> toAvro(e);
			default -> throw new IllegalStateException(
					"No Avro mapping for account event type: " + event.eventType());
		};
	}

	public com.matcodem.transactx.account.avro.AccountCreatedEvent toAvro(AccountCreatedEvent e) {
		return com.matcodem.transactx.account.avro.AccountCreatedEvent.newBuilder()
				.setEventId(e.eventId().toString())
				.setOccurredAt(e.occurredAt())
				.setAccountId(e.accountId().toString())
				.setOwnerId(e.ownerId())
				.setIban(e.iban().getValue())
				.setCurrency(com.matcodem.transactx.account.avro.AccountCurrency.valueOf(e.currency().getCode()))
				.setEmail(e.email())
				.setPhoneNumber(e.phoneNumber())
				.setSchemaVersion(1)
				.build();
	}

	public com.matcodem.transactx.account.avro.AccountDebitedEvent toAvro(AccountDebitedEvent e) {
		return com.matcodem.transactx.account.avro.AccountDebitedEvent.newBuilder()
				.setEventId(e.eventId().toString())
				.setOccurredAt(e.occurredAt())
				.setAccountId(e.accountId().toString())
				.setAmount(e.amount().getAmount())
				.setCurrency(com.matcodem.transactx.account.avro.AccountCurrency.valueOf(e.amount().getCurrency().getCode()))
				.setBalanceAfter(e.balanceAfter().getAmount())
				.setReference(e.reference())
				.setSchemaVersion(1)
				.build();
	}

	public com.matcodem.transactx.account.avro.AccountCreditedEvent toAvro(AccountCreditedEvent e) {
		return com.matcodem.transactx.account.avro.AccountCreditedEvent.newBuilder()
				.setEventId(e.eventId().toString())
				.setOccurredAt(e.occurredAt())
				.setAccountId(e.accountId().toString())
				.setAmount(e.amount().getAmount())
				.setCurrency(com.matcodem.transactx.account.avro.AccountCurrency.valueOf(e.amount().getCurrency().getCode()))
				.setBalanceAfter(e.balanceAfter().getAmount())
				.setReference(e.reference())
				.setSchemaVersion(1)
				.build();
	}

	public com.matcodem.transactx.account.avro.AccountFrozenEvent toAvro(AccountFrozenEvent e) {
		return com.matcodem.transactx.account.avro.AccountFrozenEvent.newBuilder()
				.setEventId(e.eventId().toString())
				.setOccurredAt(e.occurredAt())
				.setAccountId(e.accountId().toString())
				.setReason(e.reason())
				.setFrozenBy(null)  // automated freeze - no human actor
				.setSchemaVersion(1)
				.build();
	}
}