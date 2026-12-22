package com.airtickets.flight.repository;

import com.airtickets.flight.entity.Aircraft;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AircraftRepository extends JpaRepository<Aircraft, Long> {
    boolean existsByRegistrationNumberIgnoreCase(String registrationNumber);
}
