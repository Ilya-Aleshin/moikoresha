package com.airtickets.booking;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PassengerJpaRepository extends JpaRepository<PassengerEntity, Long> {
    Optional<PassengerEntity> findByEmailIgnoreCase(String email);
    Optional<PassengerEntity> findByDocumentNumberIgnoreCase(String documentNumber);
}
