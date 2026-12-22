package com.airtickets.booking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BookingServiceTest {
    private BookingRepository repository;
    private FlightCatalog flightCatalog;
    private TicketEventPublisher ticketEventPublisher;
    private BookingService service;

    @BeforeEach
    void setUp() {
        repository = mock(BookingRepository.class);
        flightCatalog = mock(FlightCatalog.class);
        ticketEventPublisher = mock(TicketEventPublisher.class);
        service = new BookingService(repository, flightCatalog, ticketEventPublisher);
    }

    @Test
    void booksAvailableSeat() {
        when(repository.findPassenger(7)).thenReturn(Optional.of(new Passenger(7, "Alex Doe", "alex@example.com", "DOC12345")));
        when(flightCatalog.priceFor(12)).thenReturn(Optional.of(new BigDecimal("120.00")));
        when(flightCatalog.seatExists(12, "3A")).thenReturn(true);
        when(repository.isSeatBooked(12, "3A")).thenReturn(false);
        when(repository.saveTicket(any(Ticket.class))).thenAnswer(call -> call.getArgument(0));

        Ticket ticket = service.book(7, 12, "3A");

        assertEquals(7, ticket.passengerId());
        assertEquals(12, ticket.flightId());
        assertEquals("3A", ticket.seatNumber());
        assertEquals(TicketStatus.BOOKED, ticket.status());
    }

    @Test
    void rejectsAlreadyBookedSeat() {
        when(repository.findPassenger(7)).thenReturn(Optional.of(new Passenger(7, "Alex Doe", "alex@example.com", "DOC12345")));
        when(flightCatalog.priceFor(12)).thenReturn(Optional.of(new BigDecimal("120.00")));
        when(flightCatalog.seatExists(12, "3A")).thenReturn(true);
        when(repository.isSeatBooked(12, "3A")).thenReturn(true);

        BookingException exception = assertThrows(BookingException.class, () -> service.book(7, 12, "3A"));

        assertEquals(HttpStatus.CONFLICT, exception.status());
    }

    @Test
    void cancelsBookedTicket() {
        Instant createdAt = Instant.parse("2026-01-01T10:00:00Z");
        Ticket booked = new Ticket(3, 7, 12, "3A", new BigDecimal("120.00"), TicketStatus.BOOKED, createdAt);
        when(repository.findTicket(3)).thenReturn(Optional.of(booked));
        when(repository.saveTicket(any(Ticket.class))).thenAnswer(call -> call.getArgument(0));

        Ticket cancelled = service.cancel(3);

        assertEquals(TicketStatus.CANCELLED, cancelled.status());
        assertEquals(createdAt, cancelled.createdAt());
        verify(repository).saveTicket(cancelled);
    }

    @Test
    void rejectsCancellationOfAlreadyCancelledTicket() {
        Ticket cancelled = new Ticket(3, 7, 12, "3A", new BigDecimal("120.00"), TicketStatus.CANCELLED, Instant.now());
        when(repository.findTicket(3)).thenReturn(Optional.of(cancelled));

        BookingException exception = assertThrows(BookingException.class, () -> service.cancel(3));

        assertEquals(HttpStatus.CONFLICT, exception.status());
    }
}
