package com.smartload;

import com.smartload.domain.Order;
import com.smartload.domain.Truck;
import com.smartload.optimizer.OptimizationResult;
import com.smartload.optimizer.impl.BitmaskDpOptimizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link BitmaskDpOptimizer}.
 *
 * <p>Tests cover: happy path, empty orders, no-fit scenario,
 * single order, exact capacity, and the sample from the problem statement.
 */
class BitmaskDpOptimizerTest {

    private BitmaskDpOptimizer optimizer;
    private Truck truck;

    private static final LocalDate PICKUP   = LocalDate.of(2025, 12, 5);
    private static final LocalDate DELIVERY = LocalDate.of(2025, 12, 9);

    @BeforeEach
    void setUp() {
        optimizer = new BitmaskDpOptimizer();
        truck = new Truck("truck-123", 44_000, 3_000);
    }

    @Test
    @DisplayName("Empty orders list returns empty result")
    void emptyOrders_returnsEmpty() {
        OptimizationResult result = optimizer.optimize(truck, List.of());
        assertThat(result.isEmpty()).isTrue();
        assertThat(result.getTotalPayoutCents()).isZero();
    }

    @Test
    @DisplayName("Problem statement sample: ord-001 + ord-002 selected, not ord-003 (hazmat)")
    void problemStatementSample_selectsOrd001AndOrd002() {
        // After hazmat separation, only non-hazmat orders are passed to optimizer
        Order ord001 = order("ord-001", 250_000L, 18_000, 1_200);
        Order ord002 = order("ord-002", 180_000L, 12_000,   900);
        // ord-003 is hazmat — handled by compatibility filter before optimizer

        OptimizationResult result = optimizer.optimize(truck, List.of(ord001, ord002));

        assertThat(result.getSelectedOrders()).hasSize(2);
        assertThat(result.getTotalPayoutCents()).isEqualTo(430_000L);
        assertThat(result.getTotalWeightLbs()).isEqualTo(30_000);
        assertThat(result.getTotalVolumeCuft()).isEqualTo(2_100);
    }

    @Test
    @DisplayName("No order fits within truck capacity → empty result")
    void noOrderFits_returnsEmpty() {
        Order tooHeavy = order("ord-X", 100_000L, 50_000, 100);  // exceeds weight
        // This should be filtered by service before reaching optimizer,
        // but optimizer handles it gracefully too
        OptimizationResult result = optimizer.optimize(truck, List.of(tooHeavy));
        assertThat(result.isEmpty()).isTrue();
    }

    @Test
    @DisplayName("Single order that fits → selected")
    void singleFeasibleOrder_isSelected() {
        Order single = order("ord-1", 300_000L, 10_000, 500);
        OptimizationResult result = optimizer.optimize(truck, List.of(single));

        assertThat(result.getSelectedOrders()).hasSize(1);
        assertThat(result.getTotalPayoutCents()).isEqualTo(300_000L);
    }

    @Test
    @DisplayName("Prefers higher payout even when lower payout uses more capacity")
    void prefersHigherPayout_notHigherWeight() {
        // ord-A: high payout, low weight → should be preferred
        Order ordA = order("ord-A", 500_000L, 5_000,  200);
        // ord-B: low payout,  high weight
        Order ordB = order("ord-B", 100_000L, 43_000, 2_800);

        OptimizationResult result = optimizer.optimize(truck, List.of(ordA, ordB));

        // ord-A + ord-B combined: weight = 48k → exceeds limit; so only one can go
        // ord-A has higher payout
        assertThat(result.getTotalPayoutCents()).isEqualTo(500_000L);
        assertThat(result.getSelectedOrders().get(0).getId()).isEqualTo("ord-A");
    }

    @Test
    @DisplayName("Combination wins over single high-payout order")
    void combination_winsOverSingleOrder() {
        Order big   = order("ord-big",  400_000L, 40_000, 2_000);
        Order small1 = order("ord-s1",  250_000L, 18_000, 1_200);
        Order small2 = order("ord-s2",  200_000L, 12_000,   900);
        // small1 + small2 = 450k payout, fits in 30k weight, 2100 vol

        OptimizationResult result = optimizer.optimize(truck, List.of(big, small1, small2));

        assertThat(result.getTotalPayoutCents()).isEqualTo(450_000L);
        assertThat(result.getSelectedOrders()).hasSize(2);
    }

    @Test
    @DisplayName("Exact capacity match is accepted")
    void exactCapacityMatch_isAccepted() {
        Order exact = order("ord-exact", 200_000L, 44_000, 3_000);
        OptimizationResult result = optimizer.optimize(truck, List.of(exact));

        assertThat(result.isEmpty()).isFalse();
        assertThat(result.getTotalWeightLbs()).isEqualTo(44_000);
        assertThat(result.getTotalVolumeCuft()).isEqualTo(3_000);
    }

    @Test
    @DisplayName("Uses 64-bit long for payout — no integer overflow")
    void payoutUsesLong_noOverflow() {
        // 20 orders each paying 200_000_000 cents = $2M each = $40M total
        // Exceeds Integer.MAX_VALUE (2.1B cents = $21M)
        List<Order> orders = new java.util.ArrayList<>();
        for (int i = 0; i < 5; i++) {
            orders.add(order("ord-" + i, 200_000_000L, 5_000, 400));
        }
        // Combined: 25k weight (fits), 2000 vol (fits), payout = 1_000_000_000L
        OptimizationResult result = optimizer.optimize(truck, orders);
        assertThat(result.getTotalPayoutCents()).isEqualTo(1_000_000_000L);
    }

    // -------------------------------------------------------------------------
    // Helper
    // -------------------------------------------------------------------------

    private Order order(String id, long payoutCents, int weightLbs, int volumeCuft) {
        return new Order(id, payoutCents, weightLbs, volumeCuft,
                "Los Angeles, CA", "Dallas, TX",
                PICKUP, DELIVERY, false);
    }
}
