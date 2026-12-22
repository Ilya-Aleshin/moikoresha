package com.airtickets.flight.service;

import org.springframework.http.HttpStatus;

public class FlightException extends RuntimeException {

    private final HttpStatus status;

    public FlightException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}