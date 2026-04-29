package com.smartload.controller;

import com.smartload.dto.request.OptimizeRequest;
import com.smartload.dto.response.OptimizeResponse;
import com.smartload.exception.InvalidInputException;
import com.smartload.exception.PayloadTooLargeException;
import com.smartload.service.LoadOptimizerService;
import com.smartload.validation.ValidationHandler;
import com.smartload.validation.ValidationResult;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for the Load Optimizer API.
 *
 * <h2>Endpoint</h2>
 * {@code POST /api/v1/load-optimizer/optimize}
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/load-optimizer")
@RequiredArgsConstructor
public class LoadOptimizerController {

    private final LoadOptimizerService loadOptimizerService;
    private final ValidationHandler    validationChain;

    /**
     * Optimize truck load: find the max-payout order combination that fits
     * within truck weight and volume limits.
     *
     * @param request JSON body with truck and orders list
     * @return 200 with optimal selection, 400 on bad input, 413 if too many orders
     */
    @PostMapping(
            value    = "/optimize",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<OptimizeResponse> optimize(
            @Valid @RequestBody OptimizeRequest request) {

        log.info("POST /optimize — truck={}, orders={}",
                request.getTruck().getId(),
                request.getOrders() != null ? request.getOrders().size() : 0);

        ValidationResult validationResult = validationChain.handle(request);

        if (!validationResult.isValid()) {
            if (validationResult.isPayloadTooLarge()) {
                throw new PayloadTooLargeException(validationResult.getMessage());
            }
            throw new InvalidInputException(validationResult.getMessage());
        }

        OptimizeResponse response = loadOptimizerService.optimize(request);

        log.info("POST /optimize → 200 OK — selected={}, payout={} cents",
                response.getSelectedOrderIds().size(), response.getTotalPayoutCents());

        return ResponseEntity.ok(response);
    }

    /**
     * Lightweight health endpoint (alternative to /actuator/health).
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OK");
    }
}
