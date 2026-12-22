package com.airtickets.booking;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static com.airtickets.booking.BookingDtos.TicketResponse;

@RestController
@RequestMapping("/api/reactive")
public class ReactiveTicketController {
    private final ReactiveTicketService service;

    public ReactiveTicketController(ReactiveTicketService service) {
        this.service = service;
    }

    @GetMapping("/tickets/{id}")
    public Mono<TicketResponse> ticket(@PathVariable long id) {
        return service.findById(id).map(TicketResponse::of);
    }

    @GetMapping("/passengers/{id}/tickets")
    public Flux<TicketResponse> passengerTickets(@PathVariable long id) {
        return service.findByPassengerId(id).map(TicketResponse::of);
    }

    @GetMapping(path = "/ticket-events", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<TicketEvent>> ticketEvents() {
        return service.ticketEvents().map(event -> ServerSentEvent.builder(event).event(event.type().name()).build());
    }
}
