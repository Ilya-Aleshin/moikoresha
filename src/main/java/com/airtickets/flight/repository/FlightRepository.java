
package com.airtickets.flight.repository;

import com.airtickets.flight.entity.Flight;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class FlightRepository {

    private final ConcurrentHashMap<Long, Flight> flightMap =
            new ConcurrentHashMap<>();

    private final AtomicLong idGenerator = new AtomicLong(1);

    public Flight save(Flight flight) {
        if (flight.getId() == null) {
            flight.setId(idGenerator.getAndIncrement());
        }

        flightMap.put(flight.getId(), flight);
        return flight;
    }

    public Optional<Flight> findById(Long id) {
        return Optional.ofNullable(flightMap.get(id));
    }

    public List<Flight> findAll() {
        return List.copyOf(flightMap.values());
    }

    public boolean existsByFlightNumber(String flightNumber) {
        return flightMap.values().stream()
                .anyMatch(flight ->
                        flight.getFlightNumber()
                                .equalsIgnoreCase(flightNumber));
    }
}
