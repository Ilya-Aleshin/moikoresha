
package com.airtickets.booking;

import com.airtickets.flight.entity.Aircraft;
import com.airtickets.flight.entity.Flight;
import com.airtickets.flight.repository.AircraftRepository;
import com.airtickets.flight.repository.FlightRepository;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

@Component
public class FlightCatalogAdapter implements FlightCatalog {

    private final FlightRepository flightRepository;
    private final AircraftRepository aircraftRepository;

    public FlightCatalogAdapter(
            FlightRepository flightRepository,
            AircraftRepository aircraftRepository
    ) {
        this.flightRepository = flightRepository;
        this.aircraftRepository = aircraftRepository;
    }

    @Override
    public Optional<BigDecimal> priceFor(long flightId) {
        return flightRepository.findById(flightId)
                .map(Flight::getTicketPrice);
    }

    @Override
    public boolean seatExists(long flightId, String seatNumber) {
        Optional<Flight> flightOptional =
                flightRepository.findById(flightId);

        if (flightOptional.isEmpty()) {
            return false;
        }

        Flight flight = flightOptional.get();

        Optional<Aircraft> aircraftOptional =
                aircraftRepository.findById(flight.getAircraftId());

        if (aircraftOptional.isEmpty()) {
            return false;
        }

        Aircraft aircraft = aircraftOptional.get();

        if (seatNumber == null ||
                !seatNumber.matches("(?i)[1-9][0-9]{0,2}[A-F]")) {
            return false;
        }

        String normalized = seatNumber.toUpperCase();

        int row = Integer.parseInt(
                normalized.substring(0, normalized.length() - 1)
        );

        char letter = normalized.charAt(normalized.length() - 1);

        int column = letter - 'A' + 1;

        int seatPosition = (row - 1) * 6 + column;

        return seatPosition <= aircraft.getSeatCount();
    }
}
