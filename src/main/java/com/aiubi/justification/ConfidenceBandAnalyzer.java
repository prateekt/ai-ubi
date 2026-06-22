package com.aiubi.justification;

import com.aiubi.historical.HistoricalBackcastEngine;
import com.aiubi.historical.HistoricalYearResult;

import java.util.List;

/**
 * Low / base / high confidence bands on historical AI productivity metrics
 * via penetration and operating-cost multipliers.
 */
public class ConfidenceBandAnalyzer {

    public record BandResult(
            String band,
            String description,
            double penetrationMultiplier,
            double operatingCostMultiplier,
            double netGain2024,
            double netGain2026,
            double humanToAiRatio2024,
            double affordabilityIndex1000
    ) {}

    public List<BandResult> analyze() {
        return List.of(
                runBand("Low", "Conservative: 50% penetration, 150% AI op-cost", 0.5, 1.5),
                runBand("Base", "Calibrated: BEA/McKinsey/Stanford penetration", 1.0, 1.0),
                runBand("High", "Optimistic: 130% penetration, 85% op-cost (scale efficiencies)", 1.3, 0.85)
        );
    }

    private BandResult runBand(String band, String description,
                               double penetrationMult, double opCostMult) {
        List<HistoricalYearResult> history = new HistoricalBackcastEngine()
                .run(penetrationMult, opCostMult);
        HistoricalYearResult y2024 = findYear(history, 2024);
        HistoricalYearResult y2026 = findYear(history, 2026);
        double cost1000 = com.aiubi.data.USBaseline2024
                .annualCostForMonthlyUbi(com.aiubi.data.USBaseline2024.UBI_MONTHLY_FREEDOM_DIVIDEND);
        double net2024 = y2024.productivity().getNetProductivityGain();

        return new BandResult(
                band, description, penetrationMult, opCostMult,
                net2024,
                y2026.productivity().getNetProductivityGain(),
                y2024.productivity().getHumanToAiCostRatio(),
                cost1000 > 0 ? net2024 / cost1000 : 0);
    }

    private static HistoricalYearResult findYear(List<HistoricalYearResult> history, int year) {
        return history.stream()
                .filter(r -> r.inputs().year() == year)
                .findFirst()
                .orElse(history.get(history.size() - 1));
    }
}
