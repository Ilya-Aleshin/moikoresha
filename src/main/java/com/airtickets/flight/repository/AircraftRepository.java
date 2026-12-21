
package com.airtickets.flight.repository;

import com.airtickets.flight.entity.Aircraft;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class AircraftRepository {

    private final ConcurrentHashMap<Long, Aircraft> aircraftMap =
            new ConcurrentHashMap<>();

    private final AtomicLong idGenerator = new AtomicLong(1);

    public Aircraft save(Aircraft aircraft) {
        if (aircraft.getId() == null) {
            aircraft.setId(idGenerator.getAndIncrement());
        }

        aircraftMap.put(aircraft.getId(), aircraft);
        return aircraft;
    }

    public Optional<Aircraft> findById(Long id) {
        return Optional.ofNullable(aircraftMap.get(id));
    }

    public List<Aircraft> findAll() {
        return List.copyOf(aircraftMap.values());
    }

    public boolean existsByRegistrationNumber(String registrationNumber) {
        return aircraftMap.values().stream()
                .anyMatch(aircraft ->
                        aircraft.getRegistrationNumber()
                                .equalsIgnoreCase(registrationNumber));
    }
}
