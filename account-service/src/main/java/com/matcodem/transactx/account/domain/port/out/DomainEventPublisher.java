package com.matcodem.transactx.account.domain.port.out;

import java.util.List;

import com.matcodem.transactx.account.domain.event.DomainEvent;

public interface DomainEventPublisher {

	void publish(DomainEvent event);

	void publishAll(List<DomainEvent> events);
}