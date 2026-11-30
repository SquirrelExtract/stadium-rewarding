package com.example.stadium;

import java.math.BigDecimal;

/** One row of the Preference Summary table. */
public record StandSummary(
        String position,
        int availableSeats,
        int preferredSeats,
        BigDecimal discountPrice,
        BigDecimal estimatedEarnings) {
}
