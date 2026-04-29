package com.smartload.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * Root request DTO for POST /api/v1/load-optimizer/optimize.
 *
 * <p>@Valid cascades Bean Validation into nested DTOs (TruckRequest, OrderRequest).
 * Note: orders may be an empty list — this is a valid edge case handled by the service.
 */
@Data
public class OptimizeRequest {

    @NotNull(message = "truck is required")
    @Valid
    private TruckRequest truck;

    @NotNull(message = "orders list is required (use [] for empty)")
    @Valid
    private List<OrderRequest> orders;
}
