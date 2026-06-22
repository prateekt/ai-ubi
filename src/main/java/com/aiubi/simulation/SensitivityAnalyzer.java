package com.aiubi.simulation;

import com.aiubi.model.AIDynamics;
import com.aiubi.model.MacroState;
import com.aiubi.model.TaxPolicy;
import com.aiubi.model.UBIPolicy;

import java.util.ArrayList;
import java.util.List;

/**
 * Parameter sweep sensitivity analysis over AI growth, capture, and UBI levels.
 */
public class SensitivityAnalyzer {

    public record SensitivityResult(
            double productivityGrowthRate,
            double captureRate,
            double ubiAnnualAmount,
            boolean sustainable,
            int firstSustainableYear,
            double cumulativeFiscalGap,
            double finalGdp,
            double finalGini
    ) {}

    private final int horizonYears;

    public SensitivityAnalyzer(int horizonYears) {
        this.horizonYears = horizonYears;
    }

    public List<SensitivityResult> runGrid(
            double[] productivityRates,
            double[] captureRates,
            double[] ubiAmounts) {

        List<SensitivityResult> results = new ArrayList<>();

        for (double prodRate : productivityRates) {
            for (double captureRate : captureRates) {
                for (double ubiAmount : ubiAmounts) {
                    Scenario scenario = buildScenario(prodRate, captureRate, ubiAmount);
                    SimulationEngine engine = new SimulationEngine(scenario);
                    List<MacroState> history = engine.run();

                    MacroState finalState = history.get(history.size() - 1);
                    boolean sustainable = SimulationEngine.isStableFromFirstSurplus(history);
                    int firstYear = SimulationEngine.firstSustainableYear(history);
                    double cumGap = SimulationEngine.cumulativeFiscalGap(history);

                    results.add(new SensitivityResult(
                            prodRate, captureRate, ubiAmount,
                            sustainable, firstYear, cumGap,
                            finalState.getEconomy().getGdp(),
                            finalState.getGini()));
                }
            }
        }

        return results;
    }

    public List<SensitivityResult> runDefaultGrid() {
        double[] productivityRates = {0.01, 0.02, 0.04, 0.06, 0.08, 0.10};
        double[] captureRates = {0.10, 0.20, 0.30, 0.40, 0.50, 0.60, 0.70, 0.80};
        double[] ubiAmounts = {12_000, 15_060, 18_000, 24_000, 30_000, 36_000};

        return runGrid(productivityRates, captureRates, ubiAmounts);
    }

    private Scenario buildScenario(double prodRate, double captureRate, double ubiAmount) {
        Scenario scenario = new Scenario("sensitivity", "Sensitivity sweep");
        scenario.setHorizonYears(horizonYears);

        AIDynamics ai = new AIDynamics(prodRate, 0.02, captureRate, 0.55);
        TaxPolicy tax = new TaxPolicy(0.45, 0.06, 0.15, 0.01, 0.12, 0.05, 200_000_000_000.0, 0.055, 0.50, 0.52);
        UBIPolicy ubi = new UBIPolicy(ubiAmount, 0.03, true, 1.0);

        scenario.setAiDynamics(ai);
        scenario.setTaxPolicy(tax);
        scenario.setUbiPolicy(ubi);

        return scenario;
    }
}
