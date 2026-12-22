package com.airtickets.flight.repository;

import com.airtickets.flight.entity.Flight;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FlightRepository extends JpaRepository<Flight, Long> {
    boolean existsByFlightNumberIgnoreCase(String flightNumber);
    boolean existsByFlightNumberIgnoreCaseAndIdNot(String flightNumber, Long id);
}
