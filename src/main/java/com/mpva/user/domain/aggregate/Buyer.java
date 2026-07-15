package com.mpva.user.domain.aggregate;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import com.mpva.shared.domain.BaseEntity;

@Getter
@Setter
@Entity
@Table(name = "buyers")
public class Buyer extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "id")
    private User user;

    @Column(name = "budget")
    private Float budget;

    public Buyer() {
        super();
    }

    public static Buyer create(User user, Float budget) {
        Buyer buyer = new Buyer();
        buyer.setId(user.getId());
        buyer.setUser(user);
        buyer.setBudget(budget);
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
