package com.airtickets.booking;

public record Passenger(long id, String fullName, String email, String documentNumber)
        implements java.io.Serializable {}
