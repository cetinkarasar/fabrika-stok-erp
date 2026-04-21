package com.erp.fabrika.repository;

import com.erp.fabrika.entity.NotificationAck;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationAckRepository extends JpaRepository<NotificationAck, Long> {

    List<NotificationAck> findByUser_IdAndNotificationIdIn(Long userId, Collection<String> notificationIds);

    boolean existsByUser_IdAndNotificationId(Long userId, String notificationId);
}
