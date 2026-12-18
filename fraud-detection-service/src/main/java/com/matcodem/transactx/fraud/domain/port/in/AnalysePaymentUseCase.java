package com.matcodem.transactx.fraud.domain.port.in;

import com.matcodem.transactx.fraud.domain.model.FraudCase;
import com.matcodem.transactx.fraud.domain.model.PaymentContext;

/**
 * Driving port - analyse a payment for fraud.
 */
public interface AnalysePaymentUseCase {
	FraudCase analyse(PaymentContext context);
}