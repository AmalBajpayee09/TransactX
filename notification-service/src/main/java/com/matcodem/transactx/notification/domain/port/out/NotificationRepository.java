package com.matcodem.transactx.notification.domain.port.out;

import java.util.List;
import java.util.Optional;

import com.matcodem.transactx.notification.domain.model.Notification;
import com.matcodem.transactx.notification.domain.model.NotificationId;
import com.matcodem.transactx.notification.domain.model.NotificationStatus;

public interface NotificationRepository {
	void save(Notification notification);

	void saveAll(List<Notification> notifications);

	Optional<Notification> findById(NotificationId id);

	boolean existsByCorrelationEventIdAndChannel(String correlationEventId,
	                                             com.matcodem.transactx.notification.domain.model.NotificationChannel channel);

	List<Notification> findByStatusForDispatch(NotificationStatus status, int limit);
}
