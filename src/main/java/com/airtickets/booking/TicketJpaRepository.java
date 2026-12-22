
package com.airtickets.booking;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketJpaRepository
        extends JpaRepository<TicketEntity, Long> {

    List<TicketEntity> findByPassengerIdOrderById(long passengerId);

    boolean existsByFlightIdAndSeatNumberIgnoreCaseAndStatus(
            long flightId,
            String seatNumber,
            TicketStatus status
    );

    long countByFlightIdAndStatus(
            long flightId,
            TicketStatus status
    );
}
