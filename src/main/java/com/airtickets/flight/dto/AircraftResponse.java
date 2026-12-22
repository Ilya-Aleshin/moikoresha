package com.airtickets.flight.dto;

public record AircraftResponse(
        Long id,
        String model,
        String registrationNumber,
        int seatCount
) {
}
