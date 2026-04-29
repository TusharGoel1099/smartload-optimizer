package com.smartload.validation.handlers;

import com.smartload.dto.request.OptimizeRequest;
import com.smartload.dto.request.OrderRequest;
import com.smartload.validation.ValidationHandler;
import com.smartload.validation.ValidationResult;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class DuplicateOrderIdValidationHandler extends ValidationHandler {

    @Override
    protected ValidationResult validate(OptimizeRequest request) {
        if (request.getOrders() == null || request.getOrders().isEmpty()) {
            return ValidationResult.valid();
        }

        Set<String> seen = new HashSet<>();
        for (OrderRequest order : request.getOrders()) {
            if (order.getId() == null) continue;

            if (!seen.add(order.getId())) {
                return ValidationResult.badRequest(
                        "Duplicate order ID found: '" + order.getId()
                        + "'. All order IDs must be unique within a request."
                );
            }
        }

        return ValidationResult.valid();
    }
}
