package com.mpva.escrow.domain.event;

import com.mpva.shared.domain.DomainEvent;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
public class EscrowFundedEvent extends DomainEvent {

    private final String escrowId;
    private final String propertyId;
    private final String buyerId;
    private final String sellerId;
    private final BigDecimal amount;

    public EscrowFundedEvent(String escrowId, String propertyId, String buyerId, String sellerId, BigDecimal amount) {
        super(escrowId, "EscrowTransaction");
        this.escrowId = escrowId;
        this.propertyId = propertyId;
        this.buyerId = buyerId;
        this.sellerId = sellerId;
        this.amount = amount;
    }
}
