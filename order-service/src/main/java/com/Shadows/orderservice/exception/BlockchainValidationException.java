package com.Shadows.orderservice.exception;

public class BlockchainValidationException extends RuntimeException {
    public BlockchainValidationException(String message) {
        super(message);
    }

    public BlockchainValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
