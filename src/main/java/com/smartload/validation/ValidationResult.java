package com.smartload.validation;

import lombok.Value;
import org.springframework.http.HttpStatus;

@Value
public class ValidationResult {

    boolean valid;
    String message;
    int httpStatus;

    public static ValidationResult valid() {
        return new ValidationResult(true, null, HttpStatus.OK.value());
    }

    /**
     * Represents a business-rule violation — HTTP 400.
     */
    public static ValidationResult badRequest(String message) {
        return new ValidationResult(false, message, HttpStatus.BAD_REQUEST.value());
    }

    /**
     * Represents an oversized payload — HTTP 413.
     */
    public static ValidationResult payloadTooLarge(String message) {
        return new ValidationResult(false, message, HttpStatus.PAYLOAD_TOO_LARGE.value());
    }

    public boolean isPayloadTooLarge() {
        return httpStatus == HttpStatus.PAYLOAD_TOO_LARGE.value();
    }
}
