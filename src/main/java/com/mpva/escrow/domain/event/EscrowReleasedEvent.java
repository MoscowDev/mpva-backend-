package com.mpva.escrow.domain.event;

import com.mpva.shared.domain.DomainEvent;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
public class EscrowReleasedEvent extends DomainEvent {

    private final String escrowId;
    private final String propertyId;
    private final String sellerId;
    private final BigDecimal amount;

    public EscrowReleasedEvent(String escrowId, String propertyId, String sellerId, BigDecimal amount) {
        super(escrowId, "EscrowTransaction");
        this.escrowId = escrowId;
        this.propertyId = propertyId;
        this.sellerId = sellerId;
        this.amount = amount;
    }
}
