package com.auradine.model;

import java.util.Arrays;

/** VIP tiers with lifetime-spend thresholds and order discounts. */
public enum VipTier {

    GOLD(5000, 0.05),
    PLATINUM(15000, 0.10);

    private final double threshold;
    private final double discountRate;

    VipTier(double threshold, double discountRate) {
        this.threshold = threshold;
        this.discountRate = discountRate;
    }

    public double getThreshold() { return threshold; }
    public double getDiscountRate() { return discountRate; }

    /** Highest tier reached for the given spend, or null. Uses a Java 8 stream and lambdas. */
    public static VipTier forSpend(double totalSpent) {
        return Arrays.stream(values())
                .filter(t -> totalSpent >= t.threshold)
                .reduce((first, second) -> second)   // thresholds ascend, so the last match is highest
                .orElse(null);
    }
}
