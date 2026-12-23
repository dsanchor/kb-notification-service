package com.example.bank.notification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import com.example.bank.notification.domain.Notification;
import com.example.bank.notification.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:notifications-test;DB_CLOSE_DELAY=-1")
class NotificationServiceTest {
    @Autowired NotificationService service;
    @Test
    void acceptsIdempotentEventsAndRejectsConflictingReplays() {
        service.accept("T1-completed", "C1", "T1", Notification.Type.TRANSFER_COMPLETED);
        service.accept("T1-completed", "C1", "T1", Notification.Type.TRANSFER_COMPLETED);
        assertThat(service.forCustomer("C1")).hasSize(1);
        assertThatThrownBy(() -> service.accept("T1-completed", "C2", "T1", Notification.Type.TRANSFER_COMPLETED))
            .isInstanceOf(ResponseStatusException.class);
    }
}
