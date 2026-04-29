package com.smartload.optimizer.impl;

import com.smartload.domain.Order;
import com.smartload.domain.Truck;
import com.smartload.optimizer.OptimizationResult;
import com.smartload.optimizer.OptimizationStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component("bitmaskDpOptimizer")
public class BitmaskDpOptimizer implements OptimizationStrategy {

    private static final int MAX_SUPPORTED_N = 22;

    @Override
    public OptimizationResult optimize(Truck truck, List<Order> orders) {
        int n = orders.size();

        if (n == 0) {
            log.debug("No orders provided — returning empty result");
            return OptimizationResult.empty();
        }

        if (n > MAX_SUPPORTED_N) {
            throw new IllegalArgumentException(
                    "BitmaskDpOptimizer supports at most " + MAX_SUPPORTED_N
                    + " orders. Got: " + n + ". Use BacktrackingOptimizer for larger inputs.");
        }

        log.debug("Running Bitmask DP for {} orders on truck {}", n, truck.getId());
        long startMs = System.currentTimeMillis();

        int totalMasks = 1 << n;
        long[]    dpPayout = new long[totalMasks];
        int[]     dpWeight = new int[totalMasks];
        int[]     dpVolume = new int[totalMasks];
        boolean[] dpValid  = new boolean[totalMasks];

        // Base case: empty set is always valid
        dpValid[0] = true;

        long bestPayout = 0L;
        int  bestMask   = 0;

        for (int mask = 0; mask < totalMasks; mask++) {
            if (!dpValid[mask]) continue;

            long currentPayout = dpPayout[mask];
            int  currentWeight = dpWeight[mask];
            int  currentVolume = dpVolume[mask];

            for (int i = 0; i < n; i++) {
                if ((mask & (1 << i)) != 0) continue;

                Order order = orders.get(i);

                int newWeight = currentWeight + order.getWeightLbs();
                int newVolume = currentVolume + order.getVolumeCuft();

                if (newWeight > truck.getMaxWeightLbs()) continue;
                if (newVolume > truck.getMaxVolumeCuft()) continue;

                int  newMask   = mask | (1 << i);
                long newPayout = currentPayout + order.getPayoutCents();

                // Update state only if it improves the payout for this exact subset
                if (!dpValid[newMask] || newPayout > dpPayout[newMask]) {
                    dpValid[newMask]  = true;
                    dpPayout[newMask] = newPayout;
                    dpWeight[newMask] = newWeight;
                    dpVolume[newMask] = newVolume;

                    // Track global best
                    if (newPayout > bestPayout) {
                        bestPayout = newPayout;
                        bestMask   = newMask;
                    }
                }
            }
        }

        List<Order> selected = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if ((bestMask & (1 << i)) != 0) {
                selected.add(orders.get(i));
            }
        }

        long elapsed = System.currentTimeMillis() - startMs;
        log.debug("Bitmask DP completed in {}ms. Best mask=0b{}, payout={} cents, orders={}",
                elapsed, Integer.toBinaryString(bestMask), bestPayout, selected.size());

        return OptimizationResult.builder()
                .selectedOrders(selected)
                .totalPayoutCents(dpPayout[bestMask])
                .totalWeightLbs(dpWeight[bestMask])
                .totalVolumeCuft(dpVolume[bestMask])
                .build();
    }
}
