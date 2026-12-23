package com.example.bank.notification.repository;

import com.example.bank.notification.domain.Notification;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, String> {
    List<Notification> findByCustomerIdOrderByReceivedAtDesc(String customerId);
}
