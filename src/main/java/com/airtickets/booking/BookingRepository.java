
package com.airtickets.booking;

import java.util.List;
import java.util.Optional;

public interface BookingRepository {

    Passenger savePassenger(Passenger passenger);

    Optional<Passenger> findPassenger(long id);

    List<Passenger> findPassengers();

    Optional<Passenger> findPassengerByEmail(String email);

    Optional<Passenger> findPassengerByDocumentNumber(String documentNumber);

    Ticket saveTicket(Ticket ticket);

    Optional<Ticket> findTicket(long id);

    List<Ticket> findTicketsByPassenger(long passengerId);

    boolean isSeatBooked(long flightId, String seatNumber);

    long countBookedTickets(long flightId);
}
