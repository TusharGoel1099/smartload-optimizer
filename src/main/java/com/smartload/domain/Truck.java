package com.smartload.domain;

import lombok.Value;

/**
 * Immutable domain model representing a truck with its physical constraints.
 * Uses Lombok @Value which auto-generates: all-args constructor,
 * getters, equals/hashCode/toString, and makes fields final.
 */
@Value
public class Truck {

    String id;
    int maxWeightLbs;
    int maxVolumeCuft;
}
