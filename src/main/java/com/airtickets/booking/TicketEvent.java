package com.airtickets.booking;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TicketEvent(
        UUID eventId,
        TicketEventType type,
        long ticketId,
        long passengerId,
        long flightId,
        String seatNumber,
        BigDecimal price,
        Instant occurredAt
) {}
