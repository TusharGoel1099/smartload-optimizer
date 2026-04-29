package com.smartload.service;

import com.smartload.dto.request.OptimizeRequest;
import com.smartload.dto.response.OptimizeResponse;

public interface LoadOptimizerService {

    /**
     * Runs the optimization pipeline:
     * <ol>
     *   <li>Map DTOs → domain models</li>
     *   <li>Filter orders that individually exceed truck capacity</li>
     *   <li>Group by route compatibility and hazmat class</li>
     *   <li>Run bitmask DP (or backtracking) per group</li>
     *   <li>Return the globally optimal result</li>
     * </ol>
     *
     * @param request validated request containing truck and orders
     * @return optimization result (may have empty order list if no feasible combination)
     */
    OptimizeResponse optimize(OptimizeRequest request);
}
