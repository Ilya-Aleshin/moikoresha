package com.airtickets.booking;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;

public final class BookingDtos {
    private BookingDtos() {}
    public record PassengerRequest(@NotBlank @Size(max=120) String fullName, @NotBlank @Email @Size(max=254) String email, @NotBlank @Size(min=5, max=30) String documentNumber) {}
    public record PassengerResponse(long id, String fullName, String email, String documentNumber) { static PassengerResponse of(Passenger p) { return new PassengerResponse(p.id(),p.fullName(),p.email(),p.documentNumber()); } }
    public record TicketRequest(@Positive long passengerId, @Positive long flightId, @NotBlank @Pattern(regexp="[A-Za-z0-9-]{1,10}") String seatNumber) {}
    public record TicketResponse(long id,long passengerId,long flightId,String seatNumber,BigDecimal price,TicketStatus status,Instant createdAt) { static TicketResponse of(Ticket t) { return new TicketResponse(t.id(),t.passengerId(),t.flightId(),t.seatNumber(),t.price(),t.status(),t.createdAt()); } }
}
