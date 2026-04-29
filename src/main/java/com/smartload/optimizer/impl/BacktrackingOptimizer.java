package com.smartload.optimizer.impl;

import com.smartload.domain.Order;
import com.smartload.domain.Truck;
import com.smartload.optimizer.OptimizationResult;
import com.smartload.optimizer.OptimizationStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Slf4j
@Component("backtrackingOptimizer")
public class BacktrackingOptimizer implements OptimizationStrategy {

    @Override
    public OptimizationResult optimize(Truck truck, List<Order> orders) {
        if (orders.isEmpty()) return OptimizationResult.empty();

        // Sort by payout density: maximizes pruning effectiveness
        List<Order> sorted = new ArrayList<>(orders);
        sorted.sort(Comparator.comparingDouble(
                (Order o) -> (double) o.getPayoutCents() / Math.max(1, o.getWeightLbs())
        ).reversed());

        // Precompute suffix payout sums for upper-bound pruning
        int n = sorted.size();
        long[] suffixMaxPayout = new long[n + 1];
        for (int i = n - 1; i >= 0; i--) {
            suffixMaxPayout[i] = suffixMaxPayout[i + 1] + sorted.get(i).getPayoutCents();
        }

        BacktrackResult result = new BacktrackResult();

        backtrack(sorted, truck, 0,
                0, 0, 0L,
                new ArrayList<>(),
                suffixMaxPayout,
                result);

        log.debug("Backtracking complete. Best payout={} cents, orders={}",
                result.bestPayout, result.bestOrders.size());

        return OptimizationResult.builder()
                .selectedOrders(result.bestOrders)
                .totalPayoutCents(result.bestPayout)
                .totalWeightLbs(result.bestWeight)
                .totalVolumeCuft(result.bestVolume)
                .build();
    }

    private void backtrack(
            List<Order> orders,
            Truck truck,
            int idx,
            int currWeight,
            int currVolume,
            long currPayout,
            List<Order> currSelected,
            long[] suffixMaxPayout,
            BacktrackResult result) {

        // Update best if current selection improves payout
        if (currPayout > result.bestPayout) {
            result.bestPayout = currPayout;
            result.bestWeight = currWeight;
            result.bestVolume = currVolume;
            result.bestOrders = new ArrayList<>(currSelected);
        }

        if (idx >= orders.size()) return;

        // If even taking ALL remaining items optimistically can't beat best, prune
        if (currPayout + suffixMaxPayout[idx] <= result.bestPayout) return;

        for (int i = idx; i < orders.size(); i++) {
            Order order = orders.get(i);

            int newWeight = currWeight + order.getWeightLbs();
            int newVolume = currVolume + order.getVolumeCuft();

            // Capacity pruning
            if (newWeight > truck.getMaxWeightLbs()) continue;
            if (newVolume > truck.getMaxVolumeCuft()) continue;

            currSelected.add(order);

            backtrack(orders, truck, i + 1,
                    newWeight, newVolume, currPayout + order.getPayoutCents(),
                    currSelected, suffixMaxPayout, result);

            currSelected.remove(currSelected.size() - 1);
        }
    }


    private static class BacktrackResult {
        long        bestPayout  = 0L;
        int         bestWeight  = 0;
        int         bestVolume  = 0;
        List<Order> bestOrders  = new ArrayList<>();
    }
}
