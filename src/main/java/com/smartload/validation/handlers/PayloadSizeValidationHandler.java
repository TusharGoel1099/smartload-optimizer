package com.smartload.validation.handlers;

import com.smartload.dto.request.OptimizeRequest;
import com.smartload.validation.ValidationHandler;
import com.smartload.validation.ValidationResult;
import org.springframework.stereotype.Component;

/**
 * Validation Handler #1 — Payload Size Check.
 *
 * <p>Returns HTTP 413 (Payload Too Large) if more than MAX_ORDERS are submitted.
 * This must be the <em>first</em> handler in the chain — it protects the DP algorithm
 * from receiving inputs that would cause memory or time overruns (2^n explosion).
 *
 * <p>Limit: 22 orders → 2^22 = ~4M DP states, safe for < 800ms performance target.
 */
@Component
public class PayloadSizeValidationHandler extends ValidationHandler {

    public static final int MAX_ORDERS = 22;

    @Override
    protected ValidationResult validate(OptimizeRequest request) {
        if (request.getOrders() != null && request.getOrders().size() > MAX_ORDERS) {
            return ValidationResult.payloadTooLarge(
                    "Payload too large: maximum " + MAX_ORDERS + " orders allowed. "
                    + "Received: " + request.getOrders().size() + "."
            );
        }
        return ValidationResult.valid();
    }
}
