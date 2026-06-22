package com.aiubi.historical;

import com.aiubi.data.HistoricalYearRecord;
import com.aiubi.model.AIProductivityMetrics;
import com.aiubi.model.TaxPolicy;

/**
 * Complete backcast result for one historical year.
 */
public record HistoricalYearResult(
        HistoricalYearRecord inputs,
        AIProductivityMetrics productivity,
        TaxPolicy.RevenueBreakdown revenueModerateCapture,
        TaxPolicy.RevenueBreakdown revenueStrongCapture,
        double avgWagePerFte,
        double aiOutputYoYGrowth,
        double netGainYoYGrowth,
        double cumulativeNetGainSince2020
) {}
