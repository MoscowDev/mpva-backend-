package com.mpva.user.domain.aggregate;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import com.mpva.shared.domain.BaseEntity;

@Getter
@Setter
@Entity
@Table(name = "sellers")
public class Seller extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "id")
    private User user;

    public Seller() {
        super();
    }

    public static Seller create(User user) {
        Seller seller = new Seller();
        seller.setId(user.getId());
        seller.setUser(user);
        return seller;
    }

    public void listProperty() {
        // Business logic for listing property
    }

    public void uploadDocuments() {
        // Business logic for document upload
    }

    public void receivePayment() {
        // Business logic for receiving payment
    }

    public void receiveLegalDocs() {
        // Business logic for receiving legal documents
    }
}
