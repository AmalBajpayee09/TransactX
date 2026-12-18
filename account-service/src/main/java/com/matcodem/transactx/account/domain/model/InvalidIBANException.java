package com.matcodem.transactx.account.domain.model;

public class InvalidIBANException extends RuntimeException {
	public InvalidIBANException(String message) {
		super(message);
	}
}
