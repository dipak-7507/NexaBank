package com.nexbank.notification.service;

import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.nexbank.notification.dto.NotificationResponse;
import com.nexbank.notification.dto.TransferEventMessage;
import com.nexbank.notification.entity.Notification;
import com.nexbank.notification.exception.ApiException;
import com.nexbank.notification.repository.NotificationRepository;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository repository;
    private final JavaMailSender mailSender;

    public NotificationService(NotificationRepository repository, JavaMailSender mailSender) {
        this.repository = repository;
        this.mailSender = mailSender;
    }

    public void handleTransfer(TransferEventMessage event) {
        // Kafka can deliver the same event twice; store it only once
        if (repository.existsByEventId(event.transactionId())) {
            return;
        }
        boolean ok = "COMPLETED".equals(event.status());
        String title = ok ? "Transfer successful" : "Transfer failed";
        String message = ok
                ? "Rs. " + event.amount() + " was transferred from your account."
                : "Your transfer of Rs. " + event.amount() + " could not be completed.";

        Notification n = new Notification(event.transactionId(), event.userId(), title, message);
        try {
            n = repository.save(n);
        } catch (DataIntegrityViolationException e) {
            return; // another copy won the race
        }

        // Email is best effort: the notification stays in the history even if it fails
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom("noreply@nexbank.local");
            mail.setTo(event.userId() + "@nexbank.local");
            mail.setSubject(title);
            mail.setText(message);
            mailSender.send(mail);
            n.markEmailSent();
            repository.save(n);
        } catch (Exception e) {
            log.warn("Email not sent for event {}: {}", event.transactionId(), e.getMessage());
        }
    }

    public List<NotificationResponse> mine(UUID userId, int limit) {
        int size = Math.min(Math.max(limit, 1), 50);
        return repository.findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(0, size))
                .stream().map(this::toResponse).toList();
    }

    public NotificationResponse markRead(UUID userId, UUID id) {
        Notification n = repository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Notification not found"));
        n.markRead();
        return toResponse(repository.save(n));
    }

    private NotificationResponse toResponse(Notification n) {
        return new NotificationResponse(n.getId(), n.getTitle(), n.getMessage(),
                n.isRead(), n.getCreatedAt());
    }
}
