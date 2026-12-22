package com.airtickets.flight.controller;

import com.airtickets.flight.dto.AircraftRequest;
import com.airtickets.flight.dto.AircraftResponse;
import com.airtickets.flight.service.AircraftService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/aircraft")
public class AircraftController {

    private final AircraftService aircraftService;

    public AircraftController(AircraftService aircraftService) {
        this.aircraftService = aircraftService;
    }

    @PostMapping
    public ResponseEntity<AircraftResponse> create(@Valid @RequestBody AircraftRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(aircraftService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<AircraftResponse>> findAll() {
        return ResponseEntity.ok(aircraftService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AircraftResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(aircraftService.findById(id));
    }
}
