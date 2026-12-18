package com.matcodem.transactx.fx.domain.port.out;


import java.util.List;
import java.util.Optional;

import com.matcodem.transactx.fx.domain.model.CurrencyPair;
import com.matcodem.transactx.fx.domain.model.ExchangeRate;
import com.matcodem.transactx.fx.domain.model.ExchangeRateId;

public interface ExchangeRateRepository {
	ExchangeRate save(ExchangeRate rate);

	Optional<ExchangeRate> findActiveByPair(CurrencyPair pair);

	Optional<ExchangeRate> findById(ExchangeRateId id);

	List<ExchangeRate> findAllActive();

	void supersedeAllForPair(CurrencyPair pair, ExchangeRateId newRateId);
}