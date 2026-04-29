package com.smartload.optimizer;

import com.smartload.domain.Order;
import lombok.Builder;
import lombok.Value;

import java.util.List;

/**
 * Immutable value object holding the output of an optimization run.
 *
 * <p>Design notes:
 * <ul>
 *   <li>totalPayoutCents is {@code long} — 64-bit, never float for money</li>
 *   <li>{@link #empty()} is the null-object pattern substitute: callers never deal with null</li>
 *   <li>{@link #isBetterThan(OptimizationResult)} encapsulates the comparison
 *       so the service never leaks DP internals</li>
 * </ul>
 */
@Value
@Builder
public class OptimizationResult {

    List<Order> selectedOrders;
    long totalPayoutCents;      // 64-bit integer — no float for money
    int totalWeightLbs;
    int totalVolumeCuft;

    /**
     * Null-Object Pattern: returns a valid empty result instead of null.
     * Avoids NullPointerException propagation throughout the service layer.
     */
    public static OptimizationResult empty() {
        return OptimizationResult.builder()
                .selectedOrders(List.of())
                .totalPayoutCents(0L)
                .totalWeightLbs(0)
                .totalVolumeCuft(0)
                .build();
    }

    /**
     * Compares two results by payout. Used by the service to pick the best
     * result across multiple lane/hazmat groups.
     */
    public boolean isBetterThan(OptimizationResult other) {
        return this.totalPayoutCents > other.totalPayoutCents;
    }

    public boolean isEmpty() {
        return selectedOrders == null || selectedOrders.isEmpty();
    }
}
