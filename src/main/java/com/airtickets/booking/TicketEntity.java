package com.airtickets.booking;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "tickets")
public class TicketEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "passenger_id", nullable = false)
    private Long passengerId;

    @Column(name = "flight_id", nullable = false)
    private Long flightId;

    @Column(name = "seat_number", nullable = false, length = 10)
    private String seatNumber;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TicketStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected TicketEntity() {}

    TicketEntity(Ticket ticket) {
        this.id = ticket.id() == 0 ? null : ticket.id();
        this.passengerId = ticket.passengerId();
        this.flightId = ticket.flightId();
        this.seatNumber = ticket.seatNumber();
        this.price = ticket.price();
        this.status = ticket.status();
        this.createdAt = ticket.createdAt();
    }

    Ticket toTicket() {
        return new Ticket(id, passengerId, flightId, seatNumber, price, status, createdAt);
    }
}
