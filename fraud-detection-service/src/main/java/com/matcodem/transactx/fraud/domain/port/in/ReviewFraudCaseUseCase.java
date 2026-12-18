package com.matcodem.transactx.fraud.domain.port.in;

import java.util.List;

import com.matcodem.transactx.fraud.domain.model.FraudCase;
import com.matcodem.transactx.fraud.domain.model.FraudCaseId;

public interface ReviewFraudCaseUseCase {

	FraudCase getCase(FraudCaseId id);

	List<FraudCase> getPendingReviewCases();

	void approveCase(ApproveCommand command);

	void confirmFraud(ConfirmFraudCommand command);

	record ApproveCommand(FraudCaseId caseId, String reviewedBy, String notes) {
	}

	record ConfirmFraudCommand(FraudCaseId caseId, String reviewedBy, String notes) {
	}
}
