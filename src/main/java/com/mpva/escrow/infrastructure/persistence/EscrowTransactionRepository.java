package com.mpva.escrow.infrastructure.persistence;

import com.mpva.escrow.domain.aggregate.EscrowTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EscrowTransactionRepository extends JpaRepository<EscrowTransaction, String> {
    Optional<EscrowTransaction> findByIdAndDeletedFalse(String id);
    Optional<EscrowTransaction> findByPropertyIdAndDeletedFalse(String propertyId);
}
