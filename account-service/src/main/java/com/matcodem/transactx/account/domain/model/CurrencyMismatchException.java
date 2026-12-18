package com.matcodem.transactx.account.domain.model;

public class CurrencyMismatchException extends RuntimeException {
	public CurrencyMismatchException(String message) {
		super(message);
	}
}