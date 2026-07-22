package com.mpva.escrow.application.service;

import com.mpva.escrow.application.dto.EscrowDtos.EscrowResponse;
import com.mpva.escrow.domain.aggregate.EscrowTransaction;
import com.mpva.escrow.domain.event.EscrowFundedEvent;
import com.mpva.escrow.domain.event.EscrowReleasedEvent;
import com.mpva.escrow.infrastructure.persistence.EscrowTransactionRepository;
import com.mpva.shared.domain.DomainEventPublisher;
import com.mpva.shared.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Slf4j
@Service
@Transactional
public class EscrowService {

    private final EscrowTransactionRepository escrowRepository;
    private final DomainEventPublisher eventPublisher;

    public EscrowService(EscrowTransactionRepository escrowRepository, DomainEventPublisher eventPublisher) {
        this.escrowRepository = escrowRepository;
        this.eventPublisher = eventPublisher;
    }

    public EscrowResponse createEscrow(String propertyId, String buyerId, String sellerId, BigDecimal amount) {
        EscrowTransaction escrow = new EscrowTransaction(propertyId, buyerId, sellerId, amount);
        EscrowTransaction saved = escrowRepository.save(escrow);
        eventPublisher.publishAll(saved);
        
        log.info("[ESCROW] Created and funded escrow {} for property {}", saved.getId(), propertyId);
        return mapToResponse(saved);
    }

    public EscrowResponse releaseFunds(String escrowId) {
        EscrowTransaction escrow = getEscrow(escrowId);
        escrow.release();
        EscrowTransaction saved = escrowRepository.save(escrow);
        eventPublisher.publishAll(saved);
        
        log.info("[ESCROW] Released funds for escrow {} to seller {}", saved.getId(), saved.getSellerId());
        return mapToResponse(saved);
    }

    public EscrowResponse refundEscrow(String escrowId) {
        EscrowTransaction escrow = getEscrow(escrowId);
        escrow.refund();
        EscrowTransaction saved = escrowRepository.save(escrow);
        log.info("[ESCROW] Refunded escrow {}", saved.getId());
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public EscrowResponse getEscrowResponse(String escrowId) {
        return mapToResponse(getEscrow(escrowId));
    }
    
    @Transactional(readOnly = true)
    public EscrowResponse getEscrowByPropertyId(String propertyId) {
        EscrowTransaction escrow = escrowRepository.findByPropertyIdAndDeletedFalse(propertyId)
                .orElseThrow(() -> new ResourceNotFoundException("EscrowTransaction for Property", propertyId));
        return mapToResponse(escrow);
    }

    private EscrowTransaction getEscrow(String escrowId) {
        return escrowRepository.findByIdAndDeletedFalse(escrowId)
                .orElseThrow(() -> new ResourceNotFoundException("EscrowTransaction", escrowId));
    }

    private EscrowResponse mapToResponse(EscrowTransaction escrow) {
        return new EscrowResponse(
                escrow.getId(),
                escrow.getPropertyId(),
                escrow.getBuyerId(),
                escrow.getSellerId(),
                escrow.getAmount(),
                escrow.getStatus().name(),
                escrow.getFundedAt(),
                escrow.getReleasedAt()
        );
    }
}
