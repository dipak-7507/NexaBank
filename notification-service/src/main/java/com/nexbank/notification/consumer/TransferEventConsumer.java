package com.nexbank.notification.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.nexbank.notification.dto.TransferEventMessage;
import com.nexbank.notification.service.NotificationService;

@Component
public class TransferEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(TransferEventConsumer.class);

    private final NotificationService service;
    private final ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());

    public TransferEventConsumer(NotificationService service) {
        this.service = service;
    }

    @KafkaListener(topics = "transfer-events")
    public void onMessage(String payload) {
        try {
            service.handleTransfer(mapper.readValue(payload, TransferEventMessage.class));
        } catch (Exception e) {
            // A bad message must not block the topic; real systems send it to a dead-letter topic
            log.error("Could not process transfer event: {}", e.getMessage());
        }
    }
}
