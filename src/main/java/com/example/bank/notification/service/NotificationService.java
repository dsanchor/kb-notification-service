package com.example.bank.notification.service;

import com.example.bank.notification.domain.Notification;
import com.example.bank.notification.repository.NotificationRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class NotificationService {
    private final NotificationRepository notifications;
    public NotificationService(NotificationRepository notifications) { this.notifications = notifications; }

    @Transactional
    public Notification accept(String eventId, String customerId, String transferId, Notification.Type type) {
        var existing = notifications.findById(eventId);
        if (existing.isPresent()) {
            Notification notification = existing.get();
            if (!notification.getCustomerId().equals(customerId) || !notification.getTransferId().equals(transferId)
                || notification.getType() != type) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Event ID already used");
            }
            return notification;
        }
        return notifications.save(new Notification(eventId, customerId, transferId, type));
    }

    @Transactional(readOnly = true)
    public Notification get(String eventId) {
        return notifications.findById(eventId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification not found"));
    }

    @Transactional(readOnly = true)
    public List<Notification> forCustomer(String customerId) {
        return notifications.findByCustomerIdOrderByReceivedAtDesc(customerId);
    }
}
