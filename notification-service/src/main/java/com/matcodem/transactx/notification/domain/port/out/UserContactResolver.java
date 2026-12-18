package com.matcodem.transactx.notification.domain.port.out;

import com.matcodem.transactx.notification.domain.model.RecipientContact;

public interface UserContactResolver {
	RecipientContact resolveByUserId(String userId);

	RecipientContact resolveByAccountId(String accountId);

	default RecipientContact resolve(String userId) {
		return resolveByUserId(userId);
	}
}
