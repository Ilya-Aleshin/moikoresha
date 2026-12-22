CREATE TABLE processed_ticket_events (
    event_id UUID PRIMARY KEY,
    event_type VARCHAR(30) NOT NULL
        CHECK (event_type IN ('TICKET_BOOKED', 'TICKET_CANCELLED')),
    ticket_id BIGINT NOT NULL,
    passenger_id BIGINT NOT NULL,
    flight_id BIGINT NOT NULL,
    seat_number VARCHAR(10) NOT NULL,
    price NUMERIC(10, 2) NOT NULL,
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    processed_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_processed_ticket_events_flight_id
    ON processed_ticket_events (flight_id);

CREATE INDEX idx_processed_ticket_events_ticket_id
    ON processed_ticket_events (ticket_id);
