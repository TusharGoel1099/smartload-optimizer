package com.smartload.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;

/**
 * Request DTO for the truck payload.
 * Uses @Data for mutability (Jackson deserialization requires setters or
 * all-args constructor — @Data provides both via default no-arg + setters).
 */
@Data
public class TruckRequest {

    @NotBlank(message = "Truck ID must not be blank")
    private String id;

    @Positive(message = "max_weight_lbs must be a positive integer")
    @JsonProperty("max_weight_lbs")
    private int maxWeightLbs;

    @Positive(message = "max_volume_cuft must be a positive integer")
    @JsonProperty("max_volume_cuft")
    private int maxVolumeCuft;
}
