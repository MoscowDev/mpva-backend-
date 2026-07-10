package com.mpva.notifications.infrastructure;

import com.mpva.notifications.domain.Notification;
import com.mpva.notifications.domain.NotificationChannel;
import com.mpva.notifications.domain.NotificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, String> {

    Page<Notification> findAllByRecipientIdOrderByCreatedAtDesc(String recipientId, Pageable pageable);

    @Query("SELECT n FROM Notification n WHERE n.status = 'FAILED' AND n.retryCount < 3")
    List<Notification> findRetryable();

    long countByRecipientIdAndStatusAndChannel(String recipientId,
                                                NotificationStatus status,
                                                NotificationChannel channel);
}
