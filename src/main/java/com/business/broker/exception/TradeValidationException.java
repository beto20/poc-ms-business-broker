package com.business.broker.exception;

/**
 * Thrown when a trade cannot be executed because of invalid input or
 * insufficient holdings (e.g. selling more shares than owned).
 */
public class TradeValidationException extends RuntimeException {

    public TradeValidationException(String message) {
        super(message);
    }
}
