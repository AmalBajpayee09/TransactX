package com.matcodem.transactx.account.adapter.in.web.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.matcodem.transactx.account.domain.model.AccountStatus;
import com.matcodem.transactx.account.domain.model.Currency;

public record AccountResponse(
		String id,
		String ownerId,
		String iban,
		Currency currency,
		BigDecimal balance,
		AccountStatus status,
		Instant createdAt,
		Instant updatedAt
) {
}
