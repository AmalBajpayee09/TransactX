package com.matcodem.transactx.fx.domain.port.out;

import java.util.List;

import com.matcodem.transactx.fx.domain.event.DomainEvent;

public interface FxOutboxRepository {

	void append(List<DomainEvent> events, String aggregateType);
}