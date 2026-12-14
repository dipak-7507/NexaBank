package com.nexbank.transaction.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class TransferEventPublisher {

    public static final String TOPIC = "transfer-events";
    private static final Logger log = LoggerFactory.getLogger(TransferEventPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public TransferEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Best effort: a Kafka problem must never break the money transfer itself.
     */
    public void publish(TransferEvent event) {
        try {
            kafkaTemplate.send(TOPIC, event.userId().toString(), event);
        } catch (Exception e) {
            log.warn("Could not publish transfer event {}: {}", event.transactionId(), e.getMessage());
        }
    }
}
