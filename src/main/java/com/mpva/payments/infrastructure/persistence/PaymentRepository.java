package com.mpva.payments.infrastructure.persistence;

import com.mpva.payments.domain.aggregate.Payment;
import com.mpva.payments.domain.aggregate.PaymentPurpose;
import com.mpva.payments.domain.aggregate.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, String> {

    Optional<Payment> findByPaymentReferenceAndDeletedFalse(String paymentReference);

    Optional<Payment> findByProviderReferenceAndDeletedFalse(String providerReference);

    Page<Payment> findAllByUserIdAndDeletedFalse(String userId, Pageable pageable);

    Page<Payment> findAllByEntityIdAndDeletedFalse(String entityId, Pageable pageable);

    Page<Payment> findAllByStatusAndDeletedFalse(PaymentStatus status, Pageable pageable);

    @Query("SELECT p FROM Payment p WHERE p.deleted = false AND p.status = 'PENDING' AND p.expiresAt < :now")
    List<Payment> findExpiredPendingPayments(@Param("now") Instant now);

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.deleted = false AND p.status = 'COMPLETED' AND p.purpose = :purpose")
    java.math.BigDecimal sumCompletedByPurpose(@Param("purpose") PaymentPurpose purpose);
}
