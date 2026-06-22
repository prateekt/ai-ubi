package com.aiubi.historical;

import com.aiubi.data.HistoricalUSData2020_2026;
import com.aiubi.data.HistoricalYearRecord;
import com.aiubi.model.AIProductivityMetrics;
import com.aiubi.model.Economy;
import com.aiubi.model.TaxPolicy;

import java.util.ArrayList;
import java.util.List;

/**
 * Backcasts AI productivity and capturable revenue metrics for 2020–2026 using
 * the same equations as the forward {@link com.aiubi.simulation.SimulationEngine},
 * calibrated to cited historical macro data.
 *
 * <p>Methodology: {@code docs/historical-methodology.md}
 */
public class HistoricalBackcastEngine {

    /** Observed / low-policy effective capture (~35%). */
    public static final double MODERATE_CAPTURE = 0.35;

    /** Freedom Dividend–style strong capture (~78%). */
    public static final double STRONG_CAPTURE = 0.78;

    private final TaxPolicy moderateTaxPolicy;
    private final TaxPolicy strongTaxPolicy;

    public HistoricalBackcastEngine() {
        this.moderateTaxPolicy = moderatePolicyForBackcast();
        this.strongTaxPolicy = strongPolicyForBackcast();
    }

    public List<HistoricalYearResult> run() {
        return run(1.0, 1.0);
    }

    /**
     * @param penetrationMultiplier scales calibrated AI penetration (stress tests)
     * @param operatingCostMultiplier scales AI op-cost ratio (stress tests)
     */
    public List<HistoricalYearResult> run(double penetrationMultiplier, double operatingCostMultiplier) {
        List<HistoricalYearResult> results = new ArrayList<>();
        double prevAiOutput = 0.0;
        double prevNetGain = 0.0;
        double cumulativeNetGain = 0.0;

        for (HistoricalYearRecord record : HistoricalUSData2020_2026.records()) {
            Economy economy = Economy.fromHistoricalGdp(record.gdpNominal(), record.laborShareOfIncome());

            double totalEmployment = economy.getTotalEmployment();
            double avgWagePerFte = economy.getGdp() * economy.getLaborShareOfIncome()
                    / (totalEmployment * 1_000_000);

            AIProductivityMetrics productivity = computeProductivity(
                    economy, record, avgWagePerFte, MODERATE_CAPTURE,
                    penetrationMultiplier, operatingCostMultiplier);

            double effectivePenetration = record.aiPenetration() * penetrationMultiplier;
            double fortuneAppreciation = estimateFortuneAppreciation(record, results);

            TaxPolicy.RevenueBreakdown revModerate = moderateTaxPolicy.computeCapturableRevenue(
                    economy.computeFlowAiSurplus(effectivePenetration, estimateProductivityGrowth(record)),
                    record.displacementFteMillions(),
                    avgWagePerFte,
                    record.gdpNominal(),
                    MODERATE_CAPTURE,
                    effectivePenetration,
                    fortuneAppreciation,
                    com.aiubi.data.USBaseline2024.estimatedAiAttributedWealth(
                            record.gdpNominal(), effectivePenetration),
                    record.topAiFortuneStock());

            TaxPolicy.RevenueBreakdown revStrong = strongTaxPolicy.computeCapturableRevenue(
                    economy.computeFlowAiSurplus(effectivePenetration, estimateProductivityGrowth(record)),
                    record.displacementFteMillions(),
                    avgWagePerFte,
                    record.gdpNominal(),
                    STRONG_CAPTURE,
                    effectivePenetration,
                    fortuneAppreciation,
                    com.aiubi.data.USBaseline2024.estimatedAiAttributedWealth(
                            record.gdpNominal(), effectivePenetration),
                    record.topAiFortuneStock());

            double aiOutputYoY = prevAiOutput > 0
                    ? (productivity.getAiOutputValue() - prevAiOutput) / prevAiOutput
                    : 0.0;
            double netGainYoY = prevNetGain > 0
                    ? (productivity.getNetProductivityGain() - prevNetGain) / prevNetGain
                    : 0.0;

            cumulativeNetGain += productivity.getNetProductivityGain();

            results.add(new HistoricalYearResult(
                    record,
                    productivity,
                    revModerate,
                    revStrong,
                    avgWagePerFte,
                    aiOutputYoY,
                    netGainYoY,
                    cumulativeNetGain));

            prevAiOutput = productivity.getAiOutputValue();
            prevNetGain = productivity.getNetProductivityGain();
        }

        return results;
    }

    private static AIProductivityMetrics computeProductivity(
            Economy economy,
            HistoricalYearRecord record,
            double avgWagePerFte,
            double captureRate,
            double penetrationMultiplier,
            double operatingCostMultiplier) {
        return AIProductivityMetrics.computeWithOperatingCostRatio(
                economy,
                record.aiPenetration() * penetrationMultiplier,
                record.displacementFteMillions(),
                avgWagePerFte,
                captureRate,
                record.aiOperatingCostRatio() * operatingCostMultiplier);
    }

    private static double estimateFortuneAppreciation(
            HistoricalYearRecord record, List<HistoricalYearResult> prior) {
        if (prior.isEmpty()) {
            return record.topAiFortuneStock() * 0.12;
        }
        HistoricalYearResult last = prior.get(prior.size() - 1);
        return Math.max(0, record.topAiFortuneStock() - last.inputs().topAiFortuneStock());
    }

    /**
     * Implied AI productivity growth rate from penetration step-up (see methodology doc).
     */
    static double estimateProductivityGrowth(HistoricalYearRecord record) {
        return switch (record.year()) {
            case 2020 -> 0.025;
            case 2021 -> 0.028;
            case 2022 -> 0.030;
            case 2023 -> 0.038;
            case 2024 -> 0.042;
            case 2025 -> 0.048;
            case 2026 -> 0.052;
            default -> 0.035;
        };
    }

    /**
     * Moderate policy reflects observed US effective capture of tech surplus (2020–2024).
     */
    private static TaxPolicy moderatePolicyForBackcast() {
        return new TaxPolicy(
                0.15, 0.02, 0.05, 0.0,
                0.0, 0.04, 0.0,
                0.008, 0.08, 0.05);
    }

    /**
     * Strong policy mirrors Freedom Dividend scenario (counterfactual full capture).
     */
    private static TaxPolicy strongPolicyForBackcast() {
        return new TaxPolicy(
                0.45, 0.06, 0.15, 0.01,
                0.12, 0.05, 200_000_000_000.0,
                0.055, 0.50, 0.52);
    }
}
