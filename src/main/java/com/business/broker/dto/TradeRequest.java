package com.business.broker.dto;

import java.math.BigDecimal;

/**
 * Incoming buy/sell request.
 *
 * @param symbol   ticker symbol, e.g. "AAPL"
 * @param quantity number of shares to trade (must be positive)
 * @param price    price per share at which the trade executes
 */
public record TradeRequest(String symbol, Long quantity, BigDecimal price) {
}
