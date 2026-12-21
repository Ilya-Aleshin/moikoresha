package com.airtickets.booking;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

@Component
public class DemoFlightCatalog implements FlightCatalog {
    private final Map<Long, BigDecimal> fares = Map.of(1L, new BigDecimal("120.00"), 2L, new BigDecimal("185.50"));
    public Optional<BigDecimal> priceFor(long flightId) { return Optional.ofNullable(fares.get(flightId)); }
    public boolean seatExists(long flightId, String seatNumber) { return fares.containsKey(flightId) && seatNumber.matches("(?i)[1-9][0-9]{0,2}[A-F]"); }
}
