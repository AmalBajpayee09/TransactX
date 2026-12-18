package com.matcodem.transactx.payment.domain.port.out;

import com.matcodem.transactx.payment.domain.event.DomainEvent;

public interface OutboxEventPublisher {
	void publish(DomainEvent event, String aggregateType);
}
