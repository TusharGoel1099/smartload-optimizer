package com.smartload.domain;

import lombok.Value;

import java.time.LocalDate;

@Value
public class Order {

    String id;
    long payoutCents;
    int weightLbs;
    int volumeCuft;
    String origin;
    String destination;
    LocalDate pickupDate;
    LocalDate deliveryDate;
    boolean hazmat;

    public LaneKey getLaneKey() {
        return new LaneKey(
                origin.trim().toLowerCase(),
                destination.trim().toLowerCase()
        );
    }

    /**
     * Returns true if this order can physically fit on the given truck
     * by itself (individual feasibility check — not combination check).
     */
    public boolean isFeasibleFor(Truck truck) {
        return this.weightLbs <= truck.getMaxWeightLbs()
                && this.volumeCuft <= truck.getMaxVolumeCuft();
    }
}
