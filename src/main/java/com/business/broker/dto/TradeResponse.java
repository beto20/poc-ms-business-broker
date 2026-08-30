package com.business.broker.dto;

import com.business.broker.entity.TradeType;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Result of an executed trade, including the resulting position for the symbol.
 */
public record TradeResponse(
        Long tradeId,
        String symbol,
        TradeType type,
        Long quantity,
        BigDecimal price,
        BigDecimal totalAmount,
        Long resultingHoldingQuantity,
        Instant executedAt
) {
}
