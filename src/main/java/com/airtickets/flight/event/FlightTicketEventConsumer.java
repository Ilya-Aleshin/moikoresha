package com.airtickets.flight.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class FlightTicketEventConsumer {

    public static final String TOPIC = "ticket-events";
    private static final Logger log = LoggerFactory.getLogger(FlightTicketEventConsumer.class);

    private final ObjectMapper objectMapper;
    private final FlightTicketEventService eventService;

    public FlightTicketEventConsumer(ObjectMapper objectMapper,
                                     FlightTicketEventService eventService) {
        this.objectMapper = objectMapper;
        this.eventService = eventService;
    }

    @KafkaListener(
            topics = TOPIC,
            groupId = "${app.kafka.flight-consumer-group:flight-management-consumer}"
    )
    public void consume(String payload) {
        try {
            TicketEventMessage event = objectMapper.readValue(payload, TicketEventMessage.class);
            eventService.process(event);
        } catch (Exception exception) {
            log.error("Failed to process ticket event payload: {}", payload, exception);
            throw new IllegalStateException("Flight Management could not process ticket event", exception);
        }
    }
}
