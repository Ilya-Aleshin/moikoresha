
package com.airtickets.booking;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Primary
public class JpaBookingRepository implements BookingRepository {

    private final PassengerJpaRepository passengers;
    private final TicketJpaRepository tickets;

    public JpaBookingRepository(
            PassengerJpaRepository passengers,
            TicketJpaRepository tickets
    ) {
        this.passengers = passengers;
        this.tickets = tickets;
    }

    @Override
    public Passenger savePassenger(Passenger passenger) {
        return passengers.save(new PassengerEntity(passenger)).toPassenger();
    }

    @Override
    public Optional<Passenger> findPassenger(long id) {
        return passengers.findById(id).map(PassengerEntity::toPassenger);
    }

    @Override
    public List<Passenger> findPassengers() {
        return passengers.findAll()
                .stream()
                .map(PassengerEntity::toPassenger)
                .toList();
    }

    @Override
    public Optional<Passenger> findPassengerByEmail(String email) {
        return passengers.findByEmailIgnoreCase(email)
                .map(PassengerEntity::toPassenger);
    }

    @Override
    public Optional<Passenger> findPassengerByDocumentNumber(String number) {
        return passengers.findByDocumentNumberIgnoreCase(number)
                .map(PassengerEntity::toPassenger);
    }

    @Override
    public Ticket saveTicket(Ticket ticket) {
        return tickets.save(new TicketEntity(ticket)).toTicket();
    }

    @Override
    public Optional<Ticket> findTicket(long id) {
        return tickets.findById(id).map(TicketEntity::toTicket);
    }

    @Override
    public List<Ticket> findTicketsByPassenger(long passengerId) {
        return tickets.findByPassengerIdOrderById(passengerId)
                .stream()
                .map(TicketEntity::toTicket)
                .toList();
    }

    @Override
    public boolean isSeatBooked(long flightId, String seatNumber) {
        return tickets.existsByFlightIdAndSeatNumberIgnoreCaseAndStatus(
                flightId,
                seatNumber,
                TicketStatus.BOOKED
        );
    }

    @Override
    public long countBookedTickets(long flightId) {
        return tickets.countByFlightIdAndStatus(
                flightId,
                TicketStatus.BOOKED
        );
    }
}
