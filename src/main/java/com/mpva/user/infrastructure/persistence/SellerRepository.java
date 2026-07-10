package com.mpva.user.infrastructure.persistence;

import com.mpva.user.domain.aggregate.Seller;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SellerRepository extends JpaRepository<Seller, String> {
    Optional<Seller> findByIdAndDeletedFalse(String id);
}
