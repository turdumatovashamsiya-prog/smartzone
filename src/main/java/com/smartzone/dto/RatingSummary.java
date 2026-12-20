package com.smartzone.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Average rating of a product, e.g. 4.5 from 12 reviews. */
public class RatingSummary {
    private final BigDecimal average;
    private final long count;

    public RatingSummary(BigDecimal average, long count) {
        this.average = average == null ? BigDecimal.ZERO : average.setScale(1, RoundingMode.HALF_UP);
        this.count = count;
    }

    public BigDecimal getAverage() { return average; }
    public long getCount() { return count; }
    /** Whole stars to paint (4.5 -> 5, 4.4 -> 4). */
    public int getStars() { return average.setScale(0, RoundingMode.HALF_UP).intValue(); }
}
