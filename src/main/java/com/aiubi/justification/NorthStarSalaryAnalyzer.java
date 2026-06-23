package com.aiubi.justification;

import com.aiubi.data.USBaseline2024;
import com.aiubi.historical.HistoricalBackcastEngine;
import com.aiubi.historical.HistoricalYearResult;
import com.aiubi.model.MacroState;
import com.aiubi.simulation.ScenarioLoader;
import com.aiubi.simulation.SimulationEngine;

import java.nio.file.Path;
import java.util.List;

/**
 * Analyzes the $250k/yr north-star AI salary dividend: gap, milestones, and projection path.
 */
public class NorthStarSalaryAnalyzer {

    public record Analysis(
            double annualSalaryTarget,
            double monthlySalaryTarget,
            double annualProgramCost,
            double gdpMultipleRequired,
            double perCapitaFairShare2024,
            double pctOfNorthStar2024,
            double netGain2053,
            double perCapitaIfFullyShared2053,
            double pctOfNorthStar2053,
            double poolCoversPctOfSalaryDividend2024,
            int yearsNetGainReachesProgramCostAt5Pct,
            int freedomDividendSustainableYear,
            boolean beyondHorizonWithoutFurtherGrowth
    ) {}

    public Analysis analyze() throws Exception {
        List<HistoricalYearResult> history = new HistoricalBackcastEngine().run();
        HistoricalYearResult y2024 = history.stream()
                .filter(r -> r.inputs().year() == 2024).findFirst().orElseThrow();

        var m = UbiJustificationMeasures.from(2024, y2024.inputs().population(),
                y2024.inputs().gdpNominal(), y2024.productivity(),
                y2024.inputs().topAiFortuneStock(), y2024.inputs().displacementFteMillions());

        double programCost = USBaseline2024.salaryDividendAnnualCost();
        double gdpMultiple = programCost / USBaseline2024.GDP_NOMINAL;

        List<MacroState> freedom = new SimulationEngine(
                new ScenarioLoader().load(Path.of("scenarios/freedom-dividend.json"))).run();
        MacroState y2053 = freedom.stream()
                .filter(s -> s.getProductivityMetrics() != null && s.getYear() == 2054)
                .findFirst()
                .orElse(freedom.get(freedom.size() - 1));
        double net2053 = y2053.getProductivityMetrics().getNetProductivityGain();
        long pop2053 = y2053.getPopulation().getTotal();
        double perCap2053 = net2053 / Math.max(1, pop2053);

        return new Analysis(
                USBaseline2024.UBI_ANNUAL_SALARY_TARGET,
                USBaseline2024.UBI_MONTHLY_SALARY_TARGET,
                programCost,
                gdpMultiple,
                m.perCapitaNetGain(),
                m.pctOfSalaryTarget(),
                net2053,
                perCap2053,
                perCap2053 / USBaseline2024.UBI_ANNUAL_SALARY_TARGET * 100,
                m.affordabilityIndex250k() * 100,
                yearsUntilNetGainEquals(programCost, m.netProductivityGain(), 0.05),
                SimulationEngine.firstSustainableYear(freedom),
                perCap2053 < USBaseline2024.UBI_ANNUAL_SALARY_TARGET);
    }

    private static int yearsUntilNetGainEquals(double target, double start, double growthRate) {
        if (start <= 0 || target <= start) {
            return start >= target ? 0 : Integer.MAX_VALUE;
        }
        int years = 0;
        double value = start;
        while (value < target && years < 200) {
            value *= 1.0 + growthRate;
            years++;
        }
        return years >= 200 ? Integer.MAX_VALUE : years;
    }
}
