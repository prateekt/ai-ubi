package com.aiubi.justification;

import com.aiubi.data.USBaseline2024;
import com.aiubi.model.AIProductivityMetrics;

/**
 * Derived justification metrics: per-capita dividends, affordability indices,
 * poverty/displacement comparisons, and budget-scale benchmarks.
 */
public final class UbiJustificationMeasures {

    private UbiJustificationMeasures() {}

    public record Snapshot(
            int year,
            long population,
            double gdp,
            double netProductivityGain,
            double aiOutputValue,
            double topAiFortuneStock,
            double displacedFteMillions,
            double perCapitaNetGain,
            double perCapitaMonthlyIfFullyShared,
            double surplusPctOfGdp,
            double surplusPctOfFederalReceipts,
            double affordabilityIndex500,
            double affordabilityIndex1000,
            double affordabilityIndex2000,
            double affordabilityIndex3000,
            double affordabilityIndex250k,
            double pctOfSalaryTarget,
            double fortuneYearsOfUbi1000,
            double povertyThresholdCoverage,
            double medianIncomeBoostPct,
            double minWageMultiple,
            double alaskaPfdMultiple,
            double displacedWorkerCompRatio,
            double humanToAiRatio,
            double aiShareOfGdp
    ) {}

    public static Snapshot from(
            int year,
            long population,
            double gdp,
            AIProductivityMetrics productivity,
            double topAiFortuneStock,
            double displacedFteMillions) {

        double netGain = productivity.getNetProductivityGain();
        double pop = Math.max(1, population);
        double perCapita = netGain / pop;
        double perCapitaMonthly = perCapita / 12.0;

        double cost500 = USBaseline2024.annualCostForMonthlyUbi(USBaseline2024.UBI_MONTHLY_FLOOR);
        double cost1000 = USBaseline2024.annualCostForMonthlyUbi(USBaseline2024.UBI_MONTHLY_FREEDOM_DIVIDEND);
        double cost2000 = USBaseline2024.annualCostForMonthlyUbi(USBaseline2024.UBI_MONTHLY_LIVING_WAGE);
        double cost3000 = USBaseline2024.annualCostForMonthlyUbi(USBaseline2024.UBI_MONTHLY_HIGH);
        double cost250k = USBaseline2024.salaryDividendAnnualCost();

        double displacedAnnualCost = displacedFteMillions * 1_000_000
                * (gdp * USBaseline2024.LABOR_SHARE_OF_INCOME / (160_000_000))
                * (1.0 + USBaseline2024.LABOR_BENEFITS_OVERHEAD);

        return new Snapshot(
                year,
                population,
                gdp,
                netGain,
                productivity.getAiOutputValue(),
                topAiFortuneStock,
                displacedFteMillions,
                perCapita,
                perCapitaMonthly,
                gdp > 0 ? netGain / gdp * 100 : 0,
                USBaseline2024.FEDERAL_RECEIPTS > 0 ? netGain / USBaseline2024.FEDERAL_RECEIPTS * 100 : 0,
                cost500 > 0 ? netGain / cost500 : 0,
                cost1000 > 0 ? netGain / cost1000 : 0,
                cost2000 > 0 ? netGain / cost2000 : 0,
                cost3000 > 0 ? netGain / cost3000 : 0,
                cost250k > 0 ? netGain / cost250k : 0,
                USBaseline2024.UBI_ANNUAL_SALARY_TARGET > 0
                        ? perCapita / USBaseline2024.UBI_ANNUAL_SALARY_TARGET * 100 : 0,
                cost1000 > 0 ? topAiFortuneStock / cost1000 : 0,
                USBaseline2024.POVERTY_THRESHOLD_INDIVIDUAL > 0
                        ? perCapita / USBaseline2024.POVERTY_THRESHOLD_INDIVIDUAL * 100 : 0,
                USBaseline2024.MEDIAN_HOUSEHOLD_INCOME > 0
                        ? perCapita / USBaseline2024.MEDIAN_HOUSEHOLD_INCOME * 100 : 0,
                USBaseline2024.FEDERAL_MIN_WAGE_ANNUAL > 0
                        ? perCapita / USBaseline2024.FEDERAL_MIN_WAGE_ANNUAL : 0,
                USBaseline2024.ALASKA_PFD_ANNUAL > 0 ? perCapita / USBaseline2024.ALASKA_PFD_ANNUAL : 0,
                displacedAnnualCost > 0 ? netGain / displacedAnnualCost : 0,
                productivity.getHumanToAiCostRatio(),
                productivity.aiShareOfGdp(gdp) * 100);
    }
}
