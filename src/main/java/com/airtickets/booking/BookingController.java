package com.airtickets.booking;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import static com.airtickets.booking.BookingDtos.*;

@RestController
@RequestMapping("/api")
public class BookingController {
    private final BookingService service;
    public BookingController(BookingService service) { this.service=service; }
    @PostMapping("/passengers") @ResponseStatus(HttpStatus.CREATED)
    public PassengerResponse createPassenger(@Valid @RequestBody PassengerRequest request) { return PassengerResponse.of(service.createPassenger(request.fullName(),request.email(),request.documentNumber())); }
    @GetMapping("/passengers") public List<PassengerResponse> passengers() { return service.passengers().stream().map(PassengerResponse::of).toList(); }
    @GetMapping("/passengers/{id}") public PassengerResponse passenger(@PathVariable long id) { return PassengerResponse.of(service.getPassenger(id)); }
    @GetMapping("/passengers/{id}/tickets") public List<TicketResponse> passengerTickets(@PathVariable long id) { return service.passengerTickets(id).stream().map(TicketResponse::of).toList(); }
    @PostMapping("/tickets") @ResponseStatus(HttpStatus.CREATED)
    public TicketResponse book(@Valid @RequestBody TicketRequest request) { return TicketResponse.of(service.book(request.passengerId(),request.flightId(),request.seatNumber())); }
    @GetMapping("/tickets/{id}") public TicketResponse ticket(@PathVariable long id) { return TicketResponse.of(service.getTicket(id)); }
    @PatchMapping("/tickets/{id}/cancel") public TicketResponse cancel(@PathVariable long id) { return TicketResponse.of(service.cancel(id)); }
}
