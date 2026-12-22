
package com.airtickets.booking;

import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryBookingRepository implements BookingRepository {

    private final Map<Long, Passenger> passengers = new ConcurrentHashMap<>();
    private final Map<Long, Ticket> tickets = new ConcurrentHashMap<>();

    private final AtomicLong passengerIds = new AtomicLong();
    private final AtomicLong ticketIds = new AtomicLong();

    @Override
    public Passenger savePassenger(Passenger p) {
        long id = p.id() == 0
                ? passengerIds.incrementAndGet()
                : p.id();

        Passenger saved = new Passenger(
                id,
                p.fullName(),
                p.email(),
                p.documentNumber()
        );

        passengers.put(id, saved);
        return saved;
    }

    @Override
    public Optional<Passenger> findPassenger(long id) {
        return Optional.ofNullable(passengers.get(id));
    }

    @Override
    public List<Passenger> findPassengers() {
        return passengers.values()
                .stream()
                .sorted(Comparator.comparingLong(Passenger::id))
                .toList();
    }

    @Override
    public Optional<Passenger> findPassengerByEmail(String email) {
        return passengers.values()
                .stream()
                .filter(p -> p.email().equalsIgnoreCase(email))
                .findFirst();
    }

    @Override
    public Optional<Passenger> findPassengerByDocumentNumber(
            String documentNumber
    ) {
        return passengers.values()
                .stream()
                .filter(p -> p.documentNumber()
                        .equalsIgnoreCase(documentNumber))
                .findFirst();
    }

    @Override
    public Ticket saveTicket(Ticket t) {
        long id = t.id() == 0
                ? ticketIds.incrementAndGet()
                : t.id();

        Ticket saved = new Ticket(
                id,
                t.passengerId(),
                t.flightId(),
                t.seatNumber(),
                t.price(),
                t.status(),
                t.createdAt()
        );

        tickets.put(id, saved);
        return saved;
    }

    @Override
    public Optional<Ticket> findTicket(long id) {
        return Optional.ofNullable(tickets.get(id));
    }

    @Override
    public List<Ticket> findTicketsByPassenger(long id) {
        return tickets.values()
                .stream()
                .filter(t -> t.passengerId() == id)
                .sorted(Comparator.comparingLong(Ticket::id))
                .toList();
    }

    @Override
    public boolean isSeatBooked(long flight, String seat) {
        return tickets.values()
                .stream()
                .anyMatch(t ->
                        t.flightId() == flight
                                && t.seatNumber().equalsIgnoreCase(seat)
                                && t.status() == TicketStatus.BOOKED
                );
    }

    @Override
    public long countBookedTickets(long flightId) {
        return tickets.values()
                .stream()
                .filter(t ->
                        t.flightId() == flightId
                                && t.status() == TicketStatus.BOOKED
                )
                .count();
    }
}
