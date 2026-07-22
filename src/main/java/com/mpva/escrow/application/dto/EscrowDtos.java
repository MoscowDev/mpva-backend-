package com.mpva.escrow.application.dto;

import java.math.BigDecimal;
import java.time.Instant;

public class EscrowDtos {
    
    public record EscrowResponse(
            String id,
            String propertyId,
            String buyerId,
            String sellerId,
            BigDecimal amount,
            String status,
            Instant fundedAt,
            Instant releasedAt
    ) {}
}
