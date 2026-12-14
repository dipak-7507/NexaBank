package com.nexbank.notification.entity;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "notifications",
        uniqueConstraints = @UniqueConstraint(columnNames = {"eventId"}))
public class Notification extends BaseEntity {

    // Transaction id from the Kafka event; unique so a repeated event is stored only once
    @Column(nullable = false)
    private UUID eventId;

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 300)
    private String message;

    @Column(nullable = false)
    private boolean read = false;

    @Column(nullable = false)
    private boolean emailSent = false;

    protected Notification() {
    }

    public Notification(UUID eventId, UUID userId, String title, String message) {
        this.eventId = eventId;
        this.userId = userId;
        this.title = title;
        this.message = message;
    }

    public void markRead() {
        this.read = true;
    }

    public void markEmailSent() {
        this.emailSent = true;
    }

    public UUID getEventId() {
        return eventId;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public boolean isRead() {
        return read;
    }

    public boolean isEmailSent() {
        return emailSent;
    }
}


        
    
    
        
    
    
        
    
    
        
    
    
        
    
    
        
    
