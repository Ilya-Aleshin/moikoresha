package com.airtickets.flight.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "aircraft")
public class Aircraft {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String model;

    @Column(name = "registration_number", nullable = false, length = 30, unique = true)
    private String registrationNumber;

    @Column(name = "seat_count", nullable = false)
    private int seatCount;

    protected Aircraft() {
    }

    public Aircraft(Long id, String model, String registrationNumber, int seatCount) {
        this.id = id;
        this.model = model;
        this.registrationNumber = registrationNumber;
        this.seatCount = seatCount;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
    public int getSeatCount() { return seatCount; }
    public void setSeatCount(int seatCount) { this.seatCount = seatCount; }
}
