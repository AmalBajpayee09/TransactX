package com.matcodem.transactx.fraud.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;

public record ReviewDecisionRequest(
		@NotBlank String notes
) {
}
