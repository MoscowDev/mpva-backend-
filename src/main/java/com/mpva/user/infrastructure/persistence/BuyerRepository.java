package com.mpva.user.infrastructure.persistence;

import com.mpva.user.domain.aggregate.Buyer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BuyerRepository extends JpaRepository<Buyer, String> {
    Optional<Buyer> findByIdAndDeletedFalse(String id);
}
