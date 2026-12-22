
package com.airtickets.flight.dto;

import com.airtickets.flight.entity.FlightStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FlightResponse(
        Long id,
        String flightNumber,
        String departureAirport,
        String arrivalAirport,
        LocalDateTime departureTime,
        LocalDateTime arrivalTime,
        FlightStatus status,
        Long aircraftId,
        BigDecimal ticketPrice
) implements java.io.Serializable {
}
