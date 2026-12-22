package com.airtickets.flight.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;

@Service
public class FlightTicketEventService {

    private static final Logger log = LoggerFactory.getLogger(FlightTicketEventService.class);
    private final JdbcTemplate jdbcTemplate;

    public FlightTicketEventService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(transactionManager = "transactionManager")
    public boolean process(TicketEventMessage event) {
        validate(event);

        int inserted = jdbcTemplate.update("""
                INSERT INTO processed_ticket_events
                    (event_id, event_type, ticket_id, passenger_id, flight_id,
                     seat_number, price, occurred_at, processed_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (event_id) DO NOTHING
                """,
                event.eventId(), event.type().name(), event.ticketId(),
                event.passengerId(), event.flightId(), event.seatNumber(),
                event.price(), Timestamp.from(event.occurredAt()),
                Timestamp.from(Instant.now())
        );

        if (inserted == 0) {
            log.info("Duplicate ticket event ignored: eventId={}", event.eventId());
            return false;
        }

        if (event.type() == TicketEventMessage.Type.TICKET_BOOKED) {
            log.info("TICKET_BOOKED processed: ticketId={}, flightId={}, seat={}. " +
                    "Occupancy is derived from the tickets table.",
                    event.ticketId(), event.flightId(), event.seatNumber());
        } else {
            log.info("TICKET_CANCELLED processed: ticketId={}, flightId={}, seat={}. " +
                    "Availability is derived from the tickets table.",
                    event.ticketId(), event.flightId(), event.seatNumber());
        }
        return true;
    }

    private void validate(TicketEventMessage event) {
        if (event == null || event.eventId() == null || event.type() == null
                || event.ticketId() <= 0 || event.passengerId() <= 0
                || event.flightId() <= 0 || event.seatNumber() == null
                || event.seatNumber().isBlank() || event.price() == null
                || event.occurredAt() == null) {
            throw new IllegalArgumentException("Ticket event contains missing or invalid fields");
        }
    }
}
