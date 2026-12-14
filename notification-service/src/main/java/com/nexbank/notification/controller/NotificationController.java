package com.nexbank.notification.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.nexbank.notification.dto.NotificationResponse;
import com.nexbank.notification.service.NotificationService;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService service;

    public NotificationController(NotificationService service) {
        this.service = service;
    }

    @GetMapping
    public List<NotificationResponse> mine(Authentication auth,
            @RequestParam(defaultValue = "20") int limit) {
        return service.mine(UUID.fromString(auth.getName()), limit);
    }

    @PatchMapping("/{id}/read")
    public NotificationResponse read(Authentication auth, @PathVariable UUID id) {
        return service.markRead(UUID.fromString(auth.getName()), id);
    }
}
