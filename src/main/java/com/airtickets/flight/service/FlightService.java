package com.airtickets.flight.service;

import com.airtickets.booking.BookingRepository;
import com.airtickets.flight.dto.FlightAvailabilityResponse;
import com.airtickets.flight.dto.FlightRequest;
import com.airtickets.flight.dto.FlightResponse;
import com.airtickets.flight.entity.Aircraft;
import com.airtickets.flight.entity.Flight;
import com.airtickets.flight.repository.AircraftRepository;
import com.airtickets.flight.repository.FlightRepository;
import org.springframework.http.HttpStatus;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@Transactional
public class FlightService {

    private final FlightRepository flightRepository;
    private final AircraftRepository aircraftRepository;
    private final BookingRepository bookingRepository;

    public FlightService(FlightRepository flightRepository,
                         AircraftRepository aircraftRepository,
                         BookingRepository bookingRepository) {
        this.flightRepository = flightRepository;
        this.aircraftRepository = aircraftRepository;
        this.bookingRepository = bookingRepository;
    }

    @CacheEvict(cacheNames = "flightLists", allEntries = true)
    public FlightResponse createFlight(FlightRequest request) {
        validateFlight(request);
        if (flightRepository.existsByFlightNumberIgnoreCase(request.flightNumber())) {
            throw new FlightException(HttpStatus.CONFLICT, "Рейс с таким номером уже существует");
        }

        Flight flight = new Flight(
                null, request.flightNumber().trim(),
                request.departureAirport().trim(), request.arrivalAirport().trim(),
                request.departureTime(), request.arrivalTime(), request.status(),
                request.aircraftId(), request.ticketPrice()
        );
        return toResponse(flightRepository.save(flight));
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "flightLists", key = "'all'")
    public List<FlightResponse> getAllFlights() {
        return flightRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "flights", key = "#id")
    public FlightResponse getFlightById(Long id) {
        return toResponse(findFlight(id));
    }

    @Caching(evict = {
            @CacheEvict(cacheNames = "flightLists", allEntries = true),
            @CacheEvict(cacheNames = "flights", key = "#id")
    })
    public FlightResponse updateFlight(Long id, FlightRequest request) {
        Flight flight = findFlight(id);
        validateFlight(request);

        if (flightRepository.existsByFlightNumberIgnoreCaseAndIdNot(request.flightNumber(), id)) {
            throw new FlightException(HttpStatus.CONFLICT, "Рейс с таким номером уже существует");
        }

        flight.setFlightNumber(request.flightNumber().trim());
        flight.setDepartureAirport(request.departureAirport().trim());
        flight.setArrivalAirport(request.arrivalAirport().trim());
        flight.setDepartureTime(request.departureTime());
        flight.setArrivalTime(request.arrivalTime());
        flight.setStatus(request.status());
        flight.setAircraftId(request.aircraftId());
        flight.setTicketPrice(request.ticketPrice());

        return toResponse(flightRepository.save(flight));
    }

    @Transactional(readOnly = true)
    public FlightAvailabilityResponse getAvailability(Long flightId) {
        Flight flight = findFlight(flightId);
        Aircraft aircraft = aircraftRepository.findById(flight.getAircraftId())
                .orElseThrow(() -> new FlightException(HttpStatus.NOT_FOUND, "Самолёт рейса не найден"));

        int totalSeats = aircraft.getSeatCount();
        long bookedSeats = bookingRepository.countBookedTickets(flightId);
        long availableSeats = Math.max(0, totalSeats - bookedSeats);

        BigDecimal occupancy = totalSeats == 0
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(bookedSeats).multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(totalSeats), 2, RoundingMode.HALF_UP);

        return new FlightAvailabilityResponse(
                flight.getId(), flight.getFlightNumber(), totalSeats,
                bookedSeats, availableSeats, occupancy
        );
    }

    private void validateFlight(FlightRequest request) {
        if (aircraftRepository.findById(request.aircraftId()).isEmpty()) {
            throw new FlightException(HttpStatus.NOT_FOUND,
                    "Самолёт с ID " + request.aircraftId() + " не найден");
        }
        if (request.departureAirport().equalsIgnoreCase(request.arrivalAirport())) {
            throw new FlightException(HttpStatus.BAD_REQUEST,
                    "Аэропорты отправления и прибытия не должны совпадать");
        }
        if (!request.arrivalTime().isAfter(request.departureTime())) {
            throw new FlightException(HttpStatus.BAD_REQUEST,
                    "Время прибытия должно быть позже времени отправления");
        }
    }

    private Flight findFlight(Long id) {
        return flightRepository.findById(id)
                .orElseThrow(() -> new FlightException(HttpStatus.NOT_FOUND,
                        "Рейс с ID " + id + " не найден"));
    }

    private FlightResponse toResponse(Flight flight) {
        return new FlightResponse(
                flight.getId(), flight.getFlightNumber(),
                flight.getDepartureAirport(), flight.getArrivalAirport(),
                flight.getDepartureTime(), flight.getArrivalTime(),
                flight.getStatus(), flight.getAircraftId(), flight.getTicketPrice()
        );
    }
}
