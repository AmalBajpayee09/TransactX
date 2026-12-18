package com.matcodem.transactx.fraud.domain.port.out;

import java.util.List;

import com.matcodem.transactx.fraud.domain.event.DomainEvent;

public interface FraudEventPublisher {
	void publishAll(List<DomainEvent> events);
}
