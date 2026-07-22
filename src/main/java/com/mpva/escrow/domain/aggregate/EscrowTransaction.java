package com.mpva.escrow.domain.aggregate;

import com.mpva.escrow.domain.event.EscrowFundedEvent;
import com.mpva.escrow.domain.event.EscrowReleasedEvent;
import com.mpva.shared.domain.AggregateRoot;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "escrow_transactions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EscrowTransaction extends AggregateRoot {

    private String propertyId;
    private String buyerId;
    private String sellerId;
    private BigDecimal amount;
    
    @Enumerated(EnumType.STRING)
    private EscrowStatus status;

    private Instant fundedAt;
    private Instant releasedAt;

    public EscrowTransaction(String propertyId, String buyerId, String sellerId, BigDecimal amount) {
        this.propertyId = propertyId;
        this.buyerId = buyerId;
        this.sellerId = sellerId;
        this.amount = amount;
        this.status = EscrowStatus.FUNDED;
        this.fundedAt = Instant.now();
        registerEvent(new EscrowFundedEvent(
                this.getId() == null ? UUID.randomUUID().toString() : this.getId(), 
                propertyId, buyerId, sellerId, amount
        ));
    }

    public void release() {
        if (this.status != EscrowStatus.FUNDED) {
            throw new IllegalStateException("Can only release funded escrow");
        }
        this.status = EscrowStatus.RELEASED;
        this.releasedAt = Instant.now();
        registerEvent(new EscrowReleasedEvent(this.getId(), propertyId, sellerId, amount));
    }

    public void refund() {
        if (this.status != EscrowStatus.FUNDED) {
            throw new IllegalStateException("Can only refund funded escrow");
        }
        this.status = EscrowStatus.REFUNDED;
    }
}
