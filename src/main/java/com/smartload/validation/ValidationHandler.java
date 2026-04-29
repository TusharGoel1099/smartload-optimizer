package com.smartload.validation;

import com.smartload.dto.request.OptimizeRequest;

/**
 * Chain of Responsibility Pattern: abstract base for all validation handlers.

 * <h2>Chain Assembly</h2>
 * The chain is wired once at application startup via
 * {@link com.smartload.config.ValidationChainConfig} — a Spring @Configuration class.
 * The chain is immutable after startup.
 */
public abstract class ValidationHandler {

    private ValidationHandler next;

    public ValidationHandler setNext(ValidationHandler next) {
        this.next = next;
        return next;
    }

    public final ValidationResult handle(OptimizeRequest request) {
        ValidationResult result = validate(request);

        if (!result.isValid()) {
            return result;
        }

        if (next != null) {
            return next.handle(request);
        }

        return ValidationResult.valid();
    }

    protected abstract ValidationResult validate(OptimizeRequest request);
}
