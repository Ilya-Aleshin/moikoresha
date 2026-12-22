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
    public Passenger savePassenger(Passenger p) { long id = p.id() == 0 ? passengerIds.incrementAndGet() : p.id(); Passenger saved = new Passenger(id,p.fullName(),p.email(),p.documentNumber()); passengers.put(id,saved); return saved; }
    public Optional<Passenger> findPassenger(long id) { return Optional.ofNullable(passengers.get(id)); }
    public List<Passenger> findPassengers() { return passengers.values().stream().sorted(Comparator.comparingLong(Passenger::id)).toList(); }
    public Optional<Passenger> findPassengerByEmail(String email) { return passengers.values().stream().filter(p -> p.email().equalsIgnoreCase(email)).findFirst(); }
    public Optional<Passenger> findPassengerByDocumentNumber(String documentNumber) { return passengers.values().stream().filter(p -> p.documentNumber().equalsIgnoreCase(documentNumber)).findFirst(); }
    public Ticket saveTicket(Ticket t) { long id = t.id() == 0 ? ticketIds.incrementAndGet() : t.id(); Ticket saved = new Ticket(id,t.passengerId(),t.flightId(),t.seatNumber(),t.price(),t.status(),t.createdAt()); tickets.put(id,saved); return saved; }
    public Optional<Ticket> findTicket(long id) { return Optional.ofNullable(tickets.get(id)); }
    public List<Ticket> findTicketsByPassenger(long id) { return tickets.values().stream().filter(t -> t.passengerId()==id).sorted(Comparator.comparingLong(Ticket::id)).toList(); }
    public boolean isSeatBooked(long flight, String seat) { return tickets.values().stream().anyMatch(t -> t.flightId()==flight && t.seatNumber().equalsIgnoreCase(seat) && t.status()==TicketStatus.BOOKED); }
}
