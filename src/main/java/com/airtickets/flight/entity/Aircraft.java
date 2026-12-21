
package com.airtickets.flight.entity;

public class Aircraft {

    private Long id;
    private String model;
    private String registrationNumber;
    private int seatCount;

    public Aircraft() {
    }

    public Aircraft(Long id, String model,
                    String registrationNumber, int seatCount) {
        this.id = id;
        this.model = model;
        this.registrationNumber = registrationNumber;
        this.seatCount = seatCount;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public int getSeatCount() {
        return seatCount;
    }

    public void setSeatCount(int seatCount) {
        this.seatCount = seatCount;
    }
}
