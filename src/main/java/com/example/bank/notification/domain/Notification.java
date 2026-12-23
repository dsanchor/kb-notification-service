package com.example.bank.notification.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "notification_requests")
public class Notification {
    public enum Type { TRANSFER_COMPLETED, TRANSFER_REJECTED }
    public enum Status { ACCEPTED }
    @Id @Column(length = 80) private String eventId;
    @Column(nullable = false, length = 40) private String customerId;
    @Column(nullable = false, length = 40) private String transferId;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Type type;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Status status;
    @Column(nullable = false) private Instant receivedAt;

    protected Notification() {}
    public Notification(String eventId, String customerId, String transferId, Type type) {
        this.eventId = eventId; this.customerId = customerId; this.transferId = transferId;
        this.type = type; this.status = Status.ACCEPTED; this.receivedAt = Instant.now();
    }
    public String getEventId() { return eventId; }
    public String getCustomerId() { return customerId; }
    public String getTransferId() { return transferId; }
    public Type getType() { return type; }
    public Status getStatus() { return status; }
    public Instant getReceivedAt() { return receivedAt; }
}
