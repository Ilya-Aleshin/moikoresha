package com.airtickets.booking;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "passengers", uniqueConstraints = {
        @UniqueConstraint(columnNames = "email"),
        @UniqueConstraint(columnNames = "document_number")
})
public class PassengerEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(name = "document_number", nullable = false, length = 30)
    private String documentNumber;

    protected PassengerEntity() {}

    PassengerEntity(Passenger passenger) {
        this.id = passenger.id() == 0 ? null : passenger.id();
        this.fullName = passenger.fullName();
        this.email = passenger.email();
        this.documentNumber = passenger.documentNumber();
    }

    Passenger toPassenger() {
        return new Passenger(id, fullName, email, documentNumber);
    }
    Long getId() { return id; }
    String getEmail() { return email; }
    String getDocumentNumber() { return documentNumber; }
}
