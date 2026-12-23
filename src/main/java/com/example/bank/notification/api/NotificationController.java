package com.example.bank.notification.api;

import com.example.bank.notification.domain.Notification;
import com.example.bank.notification.service.NotificationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {
    public record NotificationRequest(@NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{1,80}") String eventId,
                                      @NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{1,40}") String customerId,
                                      @NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{1,40}") String transferId,
                                      @NotNull Notification.Type type) {}
    private final NotificationService service;
    public NotificationController(NotificationService service) { this.service = service; }
    @PostMapping @ResponseStatus(HttpStatus.ACCEPTED)
    public Notification accept(@Valid @RequestBody NotificationRequest request) {
        return service.accept(request.eventId(), request.customerId(), request.transferId(), request.type());
    }
    @GetMapping("/{eventId}")
    public Notification get(@PathVariable String eventId) { return service.get(eventId); }
    @GetMapping
    public List<Notification> forCustomer(@RequestParam String customerId) { return service.forCustomer(customerId); }
}
