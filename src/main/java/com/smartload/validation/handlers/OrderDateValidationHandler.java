package com.smartload.validation.handlers;

import com.smartload.dto.request.OptimizeRequest;
import com.smartload.dto.request.OrderRequest;
import com.smartload.validation.ValidationHandler;
import com.smartload.validation.ValidationResult;
import org.springframework.stereotype.Component;

/**
 * Validation Handler #3 — Order Date Sanity Check.
 *
 * <p>Enforces that each order's {@code pickup_date} is not after its {@code delivery_date}.
 * A pickup date after delivery date is logically impossible and indicates a bad request.
 *
 * <p>Note: null dates are already caught by {@code @NotNull} Bean Validation annotations
 * on {@link com.smartload.dto.request.OrderRequest}, so we can safely call
 * {@code isAfter} here without null checks.
 */
@Component
public class OrderDateValidationHandler extends ValidationHandler {

    @Override
    protected ValidationResult validate(OptimizeRequest request) {
        if (request.getOrders() == null) return ValidationResult.valid();

        for (OrderRequest order : request.getOrders()) {
            if (order.getPickupDate() == null || order.getDeliveryDate() == null) {
                continue;  // null dates already flagged by Bean Validation (@NotNull)
            }

            if (order.getPickupDate().isAfter(order.getDeliveryDate())) {
                return ValidationResult.badRequest(
                        "Order '" + order.getId() + "': pickup_date ("
                        + order.getPickupDate() + ") cannot be after delivery_date ("
                        + order.getDeliveryDate() + ")."
                );
            }
        }

        return ValidationResult.valid();
    }
}
