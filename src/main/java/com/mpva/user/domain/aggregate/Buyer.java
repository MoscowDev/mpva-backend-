package com.mpva.user.domain.aggregate;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "buyers")
@PrimaryKeyJoinColumn(name = "id")
public class Buyer extends User {

    @Column(name = "budget")
    private Float budget;

    public Buyer() {
        super();
        this.setRole(UserRole.BUYER);
    }

    public static Buyer create(String email, String name, String passwordHash, Float budget) {
        Buyer buyer = new Buyer();
        buyer.setEmail(email);
        buyer.setName(name);
        buyer.setPassword(passwordHash);
        buyer.setBudget(budget);
        buyer.setPhoneNumber(""); 
        buyer.setStatus(UserStatus.ACTIVE);
        buyer.register();
        return buyer;
    }

    public void submitRequest() {
        // Business logic or event registration for submitting verification request
    }

    public void uploadDocuments() {
        // Business logic for document upload
    }

    public void payVerificationFee() {
        // Business logic for payment of verification fee
    }

    public void trackStatus() {
        // Business logic for tracking verification status
    }

    public void processPayment() {
        // Business logic for payment processing
    }
}
