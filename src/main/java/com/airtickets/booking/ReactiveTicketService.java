package com.airtickets.booking;

import io.r2dbc.spi.Row;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;

@Service
public class ReactiveTicketService {
    private final DatabaseClient database;

    public ReactiveTicketService(DatabaseClient database) {
        this.database = database;
    }

    public Mono<Ticket> findById(long id) {
        return database.sql("SELECT * FROM tickets WHERE id = :id")
                .bind("id", id)
                .map((row, metadata) -> toTicket(row))
                .one();
    }

    public Flux<Ticket> findByPassengerId(long passengerId) {
        return database.sql("SELECT * FROM tickets WHERE passenger_id = :passengerId ORDER BY id")
                .bind("passengerId", passengerId)
                .map((row, metadata) -> toTicket(row))
                .all();
    }

    private Ticket toTicket(Row row) {
        return new Ticket(
                row.get("id", Long.class),
                row.get("passenger_id", Long.class),
                row.get("flight_id", Long.class),
                row.get("seat_number", String.class),
                row.get("price", java.math.BigDecimal.class),
                TicketStatus.valueOf(row.get("status", String.class)),
                row.get("created_at", OffsetDateTime.class).toInstant()
        );
    }
}
