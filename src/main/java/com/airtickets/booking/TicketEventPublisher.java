package com.airtickets.booking;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class TicketEventPublisher {
    private final ApplicationEventPublisher applicationEvents;

    public TicketEventPublisher(ApplicationEventPublisher applicationEvents) {
        this.applicationEvents = applicationEvents;
    }

    public void publish(Ticket ticket, TicketEventType type) {
        applicationEvents.publishEvent(new TicketEvent(
                UUID.randomUUID(), type, ticket.id(), ticket.passengerId(),
                ticket.flightId(), ticket.seatNumber(), ticket.price(), Instant.now()
        ));
    }
}
