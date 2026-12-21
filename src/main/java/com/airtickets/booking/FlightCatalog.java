package com.airtickets.booking;

import java.math.BigDecimal;
import java.util.Optional;

/** Temporary Lab 1 boundary. Replace with the agreed Flight Management integration. */
public interface FlightCatalog {
    Optional<BigDecimal> priceFor(long flightId);
    boolean seatExists(long flightId, String seatNumber);
}
