package com.smartload.compatibility.impl;

import com.smartload.compatibility.CompatibilityFilter;
import com.smartload.domain.LaneKey;
import com.smartload.domain.Order;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Groups orders first by normalized lane key (origin → destination),
 * then splits each lane group by hazmat flag.
 *
 * <h2>Why split by hazmat?</h2>
 * A truck cannot carry hazmat and non-hazmat on the same load for safety reasons.
 * By splitting into separate groups, the optimizer never considers a mixed subset,
 * guaranteeing correctness without per-subset hazmat checks in the DP inner loop.
 *
 * <h2>Output example</h2>
 * Input: 5 orders → [LA→DFW non-hazmat ×3, LA→DFW hazmat ×1, LA→NYC non-hazmat ×1]
 * Output: 3 groups → [LA→DFW non-hazmat ×3], [LA→DFW hazmat ×1], [LA→NYC non-hazmat ×1]
 *
 * <p>The service runs DP on each group independently and picks the globally best result.
 */
@Slf4j
@Component
public class LaneCompatibilityFilter implements CompatibilityFilter {

    @Override
    public List<List<Order>> groupCompatibleOrders(List<Order> orders) {
        if (orders == null || orders.isEmpty()) {
            return Collections.emptyList();
        }

        Map<LaneKey, List<Order>> byLane = orders.stream()
                .collect(Collectors.groupingBy(
                        Order::getLaneKey,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        List<List<Order>> compatibleGroups = new ArrayList<>();

        for (Map.Entry<LaneKey, List<Order>> entry : byLane.entrySet()) {
            LaneKey lane = entry.getKey();
            List<Order> laneOrders = entry.getValue();

            List<Order> hazmatOrders = laneOrders.stream()
                    .filter(Order::isHazmat)
                    .collect(Collectors.toList());

            List<Order> nonHazmatOrders = laneOrders.stream()
                    .filter(o -> !o.isHazmat())
                    .collect(Collectors.toList());

            if (!nonHazmatOrders.isEmpty()) {
                compatibleGroups.add(nonHazmatOrders);
                log.debug("Lane [{}] → {} non-hazmat orders", lane, nonHazmatOrders.size());
            }
            if (!hazmatOrders.isEmpty()) {
                compatibleGroups.add(hazmatOrders);
                log.debug("Lane [{}] → {} hazmat orders", lane, hazmatOrders.size());
            }
        }

        log.debug("Grouped {} orders into {} compatible groups", orders.size(), compatibleGroups.size());
        return compatibleGroups;
    }
}
