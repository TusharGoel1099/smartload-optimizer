package com.smartload.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Value;

import java.util.List;


@Value
@Builder
public class OptimizeResponse {

    @JsonProperty("truck_id")
    String truckId;

    @JsonProperty("selected_order_ids")
    List<String> selectedOrderIds;

    @JsonProperty("total_payout_cents")
    long totalPayoutCents;

    @JsonProperty("total_weight_lbs")
    int totalWeightLbs;

    @JsonProperty("total_volume_cuft")
    int totalVolumeCuft;

    @JsonProperty("utilization_weight_percent")
    double utilizationWeightPercent;

    @JsonProperty("utilization_volume_percent")
    double utilizationVolumePercent;
}
