package com.business.broker.service;

import com.business.broker.dto.TradeRequest;
import com.business.broker.dto.TradeResponse;
import com.business.broker.entity.Holding;
import com.business.broker.entity.Trade;
import com.business.broker.entity.TradeType;
import com.business.broker.exception.TradeValidationException;
import com.business.broker.repository.HoldingRepository;
import com.business.broker.repository.TradeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class BrokerService {

    private final HoldingRepository holdingRepository;
    private final TradeRepository tradeRepository;

    /**
     * Buy shares: opens or increases the position for the symbol and records the trade.
     */
    @Transactional
    public TradeResponse buy(TradeRequest request) {
        validate(request);

        Holding holding = holdingRepository.findBySymbol(request.symbol())
                .orElseGet(() -> Holding.builder()
                        .symbol(request.symbol())
                        .quantity(0L)
                        .averagePrice(BigDecimal.ZERO)
                        .build());

        long previousQty = holding.getQuantity();
        long newQty = previousQty + request.quantity();

        // Recompute the volume-weighted average purchase price.
        BigDecimal previousCost = holding.getAveragePrice().multiply(BigDecimal.valueOf(previousQty));
        BigDecimal addedCost = request.price().multiply(BigDecimal.valueOf(request.quantity()));
        BigDecimal newAverage = previousCost.add(addedCost)
                .divide(BigDecimal.valueOf(newQty), 4, RoundingMode.HALF_UP);

        holding.setQuantity(newQty);
        holding.setAveragePrice(newAverage);
        holdingRepository.save(holding);

        Trade trade = recordTrade(request, TradeType.BUY);
        log.info("Executed BUY {} x{} @ {} -> holding {}", request.symbol(),
                request.quantity(), request.price(), newQty);

        return toResponse(trade, newQty);
    }

    /**
     * Sell shares: reduces the position for the symbol and records the trade.
     * Rejects the request if the position does not hold enough shares.
     */
    @Transactional
    public TradeResponse sell(TradeRequest request) {
        validate(request);

        Holding holding = holdingRepository.findBySymbol(request.symbol())
                .orElseThrow(() -> new TradeValidationException(
                        "No holding exists for symbol " + request.symbol()));

        if (holding.getQuantity() < request.quantity()) {
            throw new TradeValidationException(
                    "Insufficient shares for " + request.symbol() + ": held "
                            + holding.getQuantity() + ", requested " + request.quantity());
        }

        long newQty = holding.getQuantity() - request.quantity();
        holding.setQuantity(newQty);
        // Average price is unchanged on a sell; reset it once the position is fully closed.
        if (newQty == 0L) {
            holding.setAveragePrice(BigDecimal.ZERO);
        }
        holdingRepository.save(holding);

        Trade trade = recordTrade(request, TradeType.SELL);
        log.info("Executed SELL {} x{} @ {} -> holding {}", request.symbol(),
                request.quantity(), request.price(), newQty);

        return toResponse(trade, newQty);
    }

    private Trade recordTrade(TradeRequest request, TradeType type) {
        BigDecimal total = request.price().multiply(BigDecimal.valueOf(request.quantity()));
        Trade trade = Trade.builder()
                .symbol(request.symbol())
                .type(type)
                .quantity(request.quantity())
                .price(request.price())
                .totalAmount(total)
                .executedAt(Instant.now())
                .build();
        return tradeRepository.save(trade);
    }

    private void validate(TradeRequest request) {
        if (request.symbol() == null || request.symbol().isBlank()) {
            throw new TradeValidationException("Symbol is required");
        }
        if (request.quantity() == null || request.quantity() <= 0) {
            throw new TradeValidationException("Quantity must be a positive number");
        }
        if (request.price() == null || request.price().signum() <= 0) {
            throw new TradeValidationException("Price must be a positive number");
        }
    }

    private TradeResponse toResponse(Trade trade, long resultingHoldingQuantity) {
        return new TradeResponse(
                trade.getId(),
                trade.getSymbol(),
                trade.getType(),
                trade.getQuantity(),
                trade.getPrice(),
                trade.getTotalAmount(),
                resultingHoldingQuantity,
                trade.getExecutedAt());
    }
}
