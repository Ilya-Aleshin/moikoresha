package com.airtickets.booking;

import java.math.BigDecimal;
import java.time.Instant;

public record Ticket(long id, long passengerId, long flightId, String seatNumber,
                     BigDecimal price, TicketStatus status, Instant createdAt)
        implements java.io.Serializable {}
