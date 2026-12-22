package com.airtickets.flight.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TicketEventMessage(
        UUID eventId,
        Type type,
        long ticketId,
        long passengerId,
        long flightId,
        String seatNumber,
        BigDecimal price,
        Instant occurredAt
) {
    public enum Type {
        TICKET_BOOKED,
        TICKET_CANCELLED
    }
}
