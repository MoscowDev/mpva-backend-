package com.mpva.user.domain.aggregate;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "sellers")
@PrimaryKeyJoinColumn(name = "id")
public class Seller extends User {

    public Seller() {
        super();
        this.setRole(UserRole.SELLER);
    }

    public static Seller create(String email, String name, String passwordHash) {
        Seller seller = new Seller();
        seller.setEmail(email);
        seller.setName(name);
        seller.setPassword(passwordHash);
        seller.setPhoneNumber("");
        seller.setStatus(UserStatus.ACTIVE);
        seller.register();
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
