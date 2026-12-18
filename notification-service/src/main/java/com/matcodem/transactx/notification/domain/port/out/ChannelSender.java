package com.matcodem.transactx.notification.domain.port.out;

import com.matcodem.transactx.notification.domain.model.Notification;
import com.matcodem.transactx.notification.domain.model.NotificationChannel;

public interface ChannelSender {
	NotificationChannel channel();

	void send(Notification notification) throws ChannelSendException;
}