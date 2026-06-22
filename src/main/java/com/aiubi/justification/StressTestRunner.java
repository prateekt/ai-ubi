package com.aiubi.justification;

import com.aiubi.historical.HistoricalBackcastEngine;
import com.aiubi.historical.HistoricalYearResult;
import com.aiubi.model.AIDynamics;
import com.aiubi.model.MacroState;
import com.aiubi.simulation.Scenario;
import com.aiubi.simulation.ScenarioLoader;
import com.aiubi.simulation.SimulationEngine;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Pessimistic stress tests: half penetration, doubled AI operating cost, low growth.
 */
public class StressTestRunner {

    public record StressResult(
            String label,
            String description,
            double netGain2024,
            double netGain2026,
            double humanToAiRatio2024,
            double affordabilityIndex1000,
            boolean ubi1000Sustainable,
            int firstSustainableYear,
            double cumulativeFiscalGap
    ) {}

    public List<StressResult> runAll() throws Exception {
        List<StressResult> results = new ArrayList<>();

        results.add(runHistoricalStress(
                "Baseline historical",
                "Cited BEA/Census penetration and op-cost assumptions",
                1.0, 1.0));

        results.add(runHistoricalStress(
                "Half penetration",
                "AI penetration 50% of calibrated estimate (conservative adoption)",
                0.5, 1.0));

        results.add(runHistoricalStress(
                "Double AI operating cost",
                "AI op-cost ratio ×2 (15–18% of output vs. 7–9%)",
                1.0, 2.0));

        results.add(runHistoricalStress(
                "Combined pessimistic (historical)",
                "Half penetration AND double op-cost",
                0.5, 2.0));

        results.add(runForwardStress(
                "Freedom Dividend (baseline)",
                "Reference scenario: 5% AI growth, 78% capture",
                0.05, 0.78));

        results.add(runForwardStress(
                "Low growth stress",
                "2% AI productivity growth, 78% capture, $1k/mo UBI",
                0.02, 0.78));

        results.add(runForwardStress(
                "Moderate capture stress",
                "5% growth, 50% capture, $1k/mo UBI",
                0.05, 0.50));

        results.add(runForwardStress(
                "Combined forward pessimistic",
                "2% growth, 50% capture, $1k/mo UBI",
                0.02, 0.50));

        return results;
    }

    private StressResult runHistoricalStress(
            String label, String description,
            double penetrationMult, double opCostMult) {
        List<HistoricalYearResult> history = new HistoricalBackcastEngine()
                .run(penetrationMult, opCostMult);

        HistoricalYearResult y2024 = findYear(history, 2024);
        HistoricalYearResult y2026 = findYear(history, 2026);

        double net2024 = y2024.productivity().getNetProductivityGain();
        double cost1000 = com.aiubi.data.USBaseline2024
                .annualCostForMonthlyUbi(com.aiubi.data.USBaseline2024.UBI_MONTHLY_FREEDOM_DIVIDEND);

        return new StressResult(
                label,
                description,
                net2024,
                y2026.productivity().getNetProductivityGain(),
                y2024.productivity().getHumanToAiCostRatio(),
                cost1000 > 0 ? net2024 / cost1000 : 0,
                false,
                -1,
                0);
    }

    private StressResult runForwardStress(
            String label, String description,
            double productivityGrowth, double captureRate) throws Exception {
        Scenario base = new ScenarioLoader().load(Paths.get("scenarios/freedom-dividend.json"));
        AIDynamics ai = base.getAiDynamics().copy();
        ai.setProductivityGrowthRate(productivityGrowth);
        ai.setAiSurplusCaptureRate(captureRate);
        base.setAiDynamics(ai);

        List<MacroState> history = new SimulationEngine(base).run();
        MacroState y2024 = findState(history, 2024);
        MacroState y2026 = findState(history, 2026);

        double net2024 = y2024.getProductivityMetrics().getNetProductivityGain();
        double cost1000 = y2024.getUbiCost();

        return new StressResult(
                label,
                description,
                net2024,
                y2026.getProductivityMetrics().getNetProductivityGain(),
                y2024.getProductivityMetrics().getHumanToAiCostRatio(),
                cost1000 > 0 ? net2024 / cost1000 : 0,
                SimulationEngine.isStableFromFirstSurplus(history),
                SimulationEngine.firstSustainableYear(history),
                SimulationEngine.cumulativeFiscalGap(history));
    }

    private static HistoricalYearResult findYear(List<HistoricalYearResult> history, int year) {
        return history.stream()
                .filter(r -> r.inputs().year() == year)
                .findFirst()
                .orElse(history.get(history.size() - 1));
    }

    private static MacroState findState(List<MacroState> history, int calendarYear) {
        int lookupYear = calendarYear + 1;
        return history.stream()
                .filter(s -> s.getProductivityMetrics() != null && s.getYear() == lookupYear)
                .findFirst()
                .orElse(history.stream()
                        .filter(s -> s.getProductivityMetrics() != null)
                        .reduce((a, b) -> b)
                        .orElse(history.get(0)));
    }
}
