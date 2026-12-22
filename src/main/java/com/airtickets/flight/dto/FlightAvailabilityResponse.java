
package com.airtickets.flight.dto;

import java.math.BigDecimal;

public record FlightAvailabilityResponse(
        Long flightId,
        String flightNumber,
        int totalSeats,
        long bookedSeats,
        long availableSeats,
        BigDecimal occupancyPercentage
) {
}
