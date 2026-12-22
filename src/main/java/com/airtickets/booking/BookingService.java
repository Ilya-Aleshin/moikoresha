package com.airtickets.booking;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import java.time.Instant;
import java.util.List;

@Service
public class BookingService {
    private final BookingRepository repository;
    private final FlightCatalog flightCatalog;
    private final TicketEventPublisher ticketEventPublisher;
    public BookingService(BookingRepository repository, FlightCatalog flightCatalog, TicketEventPublisher ticketEventPublisher) {
        this.repository=repository;
        this.flightCatalog=flightCatalog;
        this.ticketEventPublisher=ticketEventPublisher;
    }
    @Transactional(transactionManager = "transactionManager")
    public synchronized Passenger createPassenger(String name, String email, String documentNumber) {
        if (repository.findPassengerByEmail(email).isPresent()) throw new BookingException(HttpStatus.CONFLICT,"Passenger email is already registered");
        String normalizedDocumentNumber = documentNumber.trim().toUpperCase();
        if (repository.findPassengerByDocumentNumber(normalizedDocumentNumber).isPresent()) throw new BookingException(HttpStatus.CONFLICT,"Passenger document number is already registered");
        return repository.savePassenger(new Passenger(0,name.trim(),email.trim().toLowerCase(),normalizedDocumentNumber));
    }
    @Cacheable(cacheNames = "passengers", key = "#id")
    public Passenger getPassenger(long id) { return repository.findPassenger(id).orElseThrow(() -> new BookingException(HttpStatus.NOT_FOUND,"Passenger not found")); }
    public List<Passenger> passengers() { return repository.findPassengers(); }
    @Transactional(transactionManager = "transactionManager")
    @CacheEvict(cacheNames = "passengerTickets", key = "#passengerId")
    public Ticket book(long passengerId,long flightId,String seat) {
        getPassenger(passengerId);
        var price=flightCatalog.priceFor(flightId).orElseThrow(() -> new BookingException(HttpStatus.NOT_FOUND,"Flight not found"));
        if (!flightCatalog.seatExists(flightId,seat)) throw new BookingException(HttpStatus.NOT_FOUND,"Seat not found on flight");
        synchronized (repository) {
            if (repository.isSeatBooked(flightId,seat)) throw new BookingException(HttpStatus.CONFLICT,"Seat is already booked");
            Ticket ticket = repository.saveTicket(new Ticket(0,passengerId,flightId,seat,price,TicketStatus.BOOKED,Instant.now()));
            ticketEventPublisher.publish(ticket, TicketEventType.TICKET_BOOKED);
            return ticket;
        }
    }
    @Cacheable(cacheNames = "tickets", key = "#id")
    public Ticket getTicket(long id) { return repository.findTicket(id).orElseThrow(() -> new BookingException(HttpStatus.NOT_FOUND,"Ticket not found")); }
    @Cacheable(cacheNames = "passengerTickets", key = "#passengerId")
    public List<Ticket> passengerTickets(long passengerId) { getPassenger(passengerId); return repository.findTicketsByPassenger(passengerId); }
    @Transactional(transactionManager = "transactionManager")
    @Caching(evict = {
            @CacheEvict(cacheNames = "passengerTickets", key = "#result.passengerId()"),
            @CacheEvict(cacheNames = "tickets", key = "#id")
    })
    public Ticket cancel(long id) {
        Ticket ticket=getTicket(id);
        if (ticket.status()!=TicketStatus.BOOKED) throw new BookingException(HttpStatus.CONFLICT,"Only booked tickets can be cancelled");
        Ticket cancelled=new Ticket(ticket.id(),ticket.passengerId(),ticket.flightId(),ticket.seatNumber(),ticket.price(),TicketStatus.CANCELLED,ticket.createdAt());
        Ticket saved = repository.saveTicket(cancelled);
        ticketEventPublisher.publish(saved, TicketEventType.TICKET_CANCELLED);
        return saved;
    }
}
