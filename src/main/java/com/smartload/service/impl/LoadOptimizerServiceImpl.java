package com.smartload.service.impl;

import com.smartload.compatibility.CompatibilityFilter;
import com.smartload.domain.Order;
import com.smartload.domain.Truck;
import com.smartload.dto.request.OptimizeRequest;
import com.smartload.dto.response.OptimizeResponse;
import com.smartload.mapper.DomainMapper;
import com.smartload.optimizer.OptimizationResult;
import com.smartload.optimizer.OptimizerFactory;
import com.smartload.service.LoadOptimizerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Core orchestration service — the "director" that coordinates:
 * <ol>
 *   <li>{@link DomainMapper}         — DTO → domain</li>
 *   <li>Individual feasibility filter — drop orders that can never fit alone</li>
 *   <li>{@link CompatibilityFilter}  — group by lane + hazmat class</li>
 *   <li>{@link OptimizerFactory}     — select algorithm per group size</li>
 *   <li>Best-result selection        — pick max-payout result across groups</li>
 *   <li>Response building            — compute utilization percentages</li>
 * </ol>
 *
 * <h2>Why filter individually infeasible orders early?</h2>
 * An order that weighs more than the truck's max weight can <em>never</em> be part
 * of any valid combination. Removing it before DP reduces n and halves (or more)
 * the state space in many realistic scenarios.
 *
 * <h2>Money Precision</h2>
 * All payout arithmetic uses {@code long} (64-bit integers). Utilization
 * percentages use {@link BigDecimal} with {@link RoundingMode#HALF_UP} to
 * avoid floating-point rounding surprises.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LoadOptimizerServiceImpl implements LoadOptimizerService {

    private final DomainMapper          domainMapper;
    private final CompatibilityFilter   compatibilityFilter;
    private final OptimizerFactory      optimizerFactory;

    @Override
    public OptimizeResponse optimize(OptimizeRequest request) {
        Truck truck = domainMapper.toTruck(request.getTruck());
        List<Order> allOrders = domainMapper.toOrders(request.getOrders());

        log.info("Optimizing load for truck [{}] with {} submitted orders",
                truck.getId(), allOrders.size());

        // --- Step 1: Filter out individually infeasible orders ---
        // An order heavier or bulkier than the truck alone can never be selected.
        List<Order> feasibleOrders = allOrders.stream()
                .filter(o -> o.isFeasibleFor(truck))
                .collect(Collectors.toList());

        int dropped = allOrders.size() - feasibleOrders.size();
        if (dropped > 0) {
            log.info("Dropped {} order(s) that individually exceed truck capacity", dropped);
        }

        if (feasibleOrders.isEmpty()) {
            log.info("No feasible orders remain after individual capacity check");
            return buildEmptyResponse(truck);
        }

        // --- Step 2: Group by route compatibility + hazmat class ---
        List<List<Order>> compatibleGroups = compatibilityFilter.groupCompatibleOrders(feasibleOrders);

        if (compatibleGroups.isEmpty()) {
            log.info("No compatible order groups found");
            return buildEmptyResponse(truck);
        }

        // --- Step 3: Run optimizer per group, keep global best ---
        OptimizationResult bestResult = OptimizationResult.empty();

        for (List<Order> group : compatibleGroups) {
            OptimizationResult groupResult = optimizerFactory
                    .getStrategy(group.size())
                    .optimize(truck, group);

            if (groupResult.isBetterThan(bestResult)) {
                bestResult = groupResult;
            }
        }

        log.info("Optimization complete: {} orders selected, payout={} cents",
                bestResult.getSelectedOrders().size(), bestResult.getTotalPayoutCents());

        return buildResponse(truck, bestResult);
    }

    // -------------------------------------------------------------------------
    // Response builders
    // -------------------------------------------------------------------------

    private OptimizeResponse buildResponse(Truck truck, OptimizationResult result) {
        List<String> selectedIds = result.getSelectedOrders().stream()
                .map(Order::getId)
                .collect(Collectors.toList());

        double weightUtil = roundToTwoDecimals(
                (double) result.getTotalWeightLbs() / truck.getMaxWeightLbs() * 100.0);
        double volumeUtil = roundToTwoDecimals(
                (double) result.getTotalVolumeCuft() / truck.getMaxVolumeCuft() * 100.0);

        return OptimizeResponse.builder()
                .truckId(truck.getId())
                .selectedOrderIds(selectedIds)
                .totalPayoutCents(result.getTotalPayoutCents())
                .totalWeightLbs(result.getTotalWeightLbs())
                .totalVolumeCuft(result.getTotalVolumeCuft())
                .utilizationWeightPercent(weightUtil)
                .utilizationVolumePercent(volumeUtil)
                .build();
    }

    private OptimizeResponse buildEmptyResponse(Truck truck) {
        return OptimizeResponse.builder()
                .truckId(truck.getId())
                .selectedOrderIds(List.of())
                .totalPayoutCents(0L)
                .totalWeightLbs(0)
                .totalVolumeCuft(0)
                .utilizationWeightPercent(0.0)
                .utilizationVolumePercent(0.0)
                .build();
    }

    /**
     * Rounds a double to 2 decimal places using HALF_UP.
     * Uses BigDecimal to avoid IEEE 754 floating-point artifacts.
     * Example: 68.181818... → 68.18
     */
    private double roundToTwoDecimals(double value) {
        return BigDecimal.valueOf(value)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
