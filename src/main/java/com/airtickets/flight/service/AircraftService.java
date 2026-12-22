package com.airtickets.flight.service;

import com.airtickets.flight.dto.AircraftRequest;
import com.airtickets.flight.dto.AircraftResponse;
import com.airtickets.flight.entity.Aircraft;
import com.airtickets.flight.repository.AircraftRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AircraftService {

    private final AircraftRepository repository;

    public AircraftService(AircraftRepository repository) {
        this.repository = repository;
    }

    public AircraftResponse create(AircraftRequest request) {
        String registration = request.registrationNumber().trim().toUpperCase();
        if (repository.existsByRegistrationNumberIgnoreCase(registration)) {
            throw new FlightException(HttpStatus.CONFLICT,
                    "Самолёт с таким регистрационным номером уже существует");
        }
        Aircraft aircraft = new Aircraft(
                null, request.model().trim(), registration, request.seatCount());
        return toResponse(repository.save(aircraft));
    }

    @Transactional(readOnly = true)
    public List<AircraftResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AircraftResponse findById(Long id) {
        return repository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new FlightException(
                        HttpStatus.NOT_FOUND, "Самолёт с ID " + id + " не найден"));
    }

    private AircraftResponse toResponse(Aircraft aircraft) {
        return new AircraftResponse(aircraft.getId(), aircraft.getModel(),
                aircraft.getRegistrationNumber(), aircraft.getSeatCount());
    }
}
