package com.smartload.domain;

/**
 * Value object (Java record) representing a normalized shipping lane.
 * Used as a grouping key to enforce route compatibility between orders.
 *
 * <p>Normalization (lowercase, trimmed) is applied at the Order level
 * before constructing this record, so equality is reliable.
 *
 * <p>Example: ("los angeles, ca", "dallas, tx")
 */
public record LaneKey(String origin, String destination) {

    @Override
    public String toString() {
        return origin + " -> " + destination;
    }
}
