package com.smartload.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when the orders list exceeds the maximum supported size (HTTP 413).
 * The bitmask DP algorithm supports at most 22 orders (2^22 ≈ 4M states).
 */
@ResponseStatus(HttpStatus.PAYLOAD_TOO_LARGE)
public class PayloadTooLargeException extends RuntimeException {

    public PayloadTooLargeException(String message) {
        super(message);
    }
}
