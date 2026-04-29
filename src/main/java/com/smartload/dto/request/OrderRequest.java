package com.smartload.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDate;

/**
 * Request DTO for a single order.
 *
 * <p>Key design decisions:
 * <ul>
 *   <li>{@code payoutCents} is {@code long} — 64-bit integer for money, never float</li>
 *   <li>Date fields use {@code LocalDate} for safe, timezone-agnostic handling</li>
 *   <li>{@code hazmat} field uses primitive boolean (defaults to false if omitted in JSON)</li>
 * </ul>
 */
@Data
public class OrderRequest {

    @NotBlank(message = "Order ID must not be blank")
    private String id;

    @Positive(message = "payout_cents must be a positive integer")
    @JsonProperty("payout_cents")
    private long payoutCents;   // long = 64-bit; never float/double for currency

    @Positive(message = "weight_lbs must be a positive integer")
    @JsonProperty("weight_lbs")
    private int weightLbs;

    @Positive(message = "volume_cuft must be a positive integer")
    @JsonProperty("volume_cuft")
    private int volumeCuft;

    @NotBlank(message = "origin must not be blank")
    private String origin;

    @NotBlank(message = "destination must not be blank")
    private String destination;

    @NotNull(message = "pickup_date is required (format: yyyy-MM-dd)")
    @JsonProperty("pickup_date")
    private LocalDate pickupDate;

    @NotNull(message = "delivery_date is required (format: yyyy-MM-dd)")
    @JsonProperty("delivery_date")
    private LocalDate deliveryDate;

    @JsonProperty("is_hazmat")
    private boolean hazmat;     // defaults to false if omitted — safe default
}
