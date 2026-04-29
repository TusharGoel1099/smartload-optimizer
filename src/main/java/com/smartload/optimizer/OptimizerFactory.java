package com.smartload.optimizer;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/**
 * Factory Pattern: selects the appropriate {@link OptimizationStrategy}
 * based on the number of orders.
 *
 * <h2>Strategy Selection Logic</h2>
 * <pre>
 *   n ≤ 22  →  BitmaskDpOptimizer   (exact, O(n·2^n), ~4M states max)
 *   n > 22  →  BacktrackingOptimizer (pruned DFS, no bitmask size limit)
 * </pre>
 *
 * <p>This is the only place that knows which algorithm to use.
 * Service and controller are completely decoupled from algorithm selection
 * (Open/Closed Principle — add a new strategy without touching callers).
 *
 * <p>To add a new strategy (e.g., GreedyOptimizer for ultra-large n):
 * <ol>
 *   <li>Implement {@link OptimizationStrategy}</li>
 *   <li>Annotate with {@code @Component("greedyOptimizer")}</li>
 *   <li>Inject and add a new threshold branch here</li>
 * </ol>
 */
@Slf4j
@Component
public class OptimizerFactory {

    static final int BITMASK_DP_THRESHOLD = 22;

    private final OptimizationStrategy bitmaskDpOptimizer;
    private final OptimizationStrategy backtrackingOptimizer;

    public OptimizerFactory(
            @Qualifier("bitmaskDpOptimizer")    OptimizationStrategy bitmaskDpOptimizer,
            @Qualifier("backtrackingOptimizer") OptimizationStrategy backtrackingOptimizer) {
        this.bitmaskDpOptimizer    = bitmaskDpOptimizer;
        this.backtrackingOptimizer = backtrackingOptimizer;
    }

    /**
     * Returns the optimal strategy for the given order count.
     *
     * @param orderCount number of orders to optimize
     * @return the selected strategy (never null)
     */
    public OptimizationStrategy getStrategy(int orderCount) {
        if (orderCount <= BITMASK_DP_THRESHOLD) {
            log.debug("Selected BitmaskDpOptimizer for n={}", orderCount);
            return bitmaskDpOptimizer;
        }
        log.debug("Selected BacktrackingOptimizer for n={} (exceeds bitmask threshold {})",
                orderCount, BITMASK_DP_THRESHOLD);
        return backtrackingOptimizer;
    }
}
