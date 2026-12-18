package com.matcodem.transactx.account.domain.port.out;

import com.matcodem.transactx.account.domain.model.IBAN;

public interface IBANGenerator {
	IBAN generate();
}
