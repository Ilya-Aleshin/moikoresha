package com.airtickets.booking;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import tools.jackson.databind.ObjectMapper;

@Component
public class KafkaTicketEventListener {
    public static final String TOPIC = "ticket-events";
    private static final Logger log = LoggerFactory.getLogger(KafkaTicketEventListener.class);
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public KafkaTicketEventListener(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void send(TicketEvent event) {
        try {
            String json = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(TOPIC, event.ticketId() + ":" + event.eventId(), json)
                .whenComplete((result, error) -> {
                    if (error != null) {
                        log.error("Failed to send ticket event {}", event.eventId(), error);
                    } else {
                        log.info("Sent {} event for ticket {} to Kafka", event.type(), event.ticketId());
                    }
                });
        } catch (Exception error) {
            log.error("Failed to serialize ticket event {}", event.eventId(), error);
        }
    }
}
