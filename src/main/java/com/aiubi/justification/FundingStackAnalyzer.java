package com.aiubi.justification;

import com.aiubi.data.USBaseline2024;
import com.aiubi.historical.HistoricalBackcastEngine;
import com.aiubi.historical.HistoricalYearResult;
import com.aiubi.model.MacroState;
import com.aiubi.model.TaxPolicy;
import com.aiubi.simulation.ScenarioLoader;
import com.aiubi.simulation.SimulationEngine;

import java.nio.file.Path;
import java.util.List;

/**
 * Shows how revenue channels — not just the productivity pool — close the UBI funding gap.
 */
public class FundingStackAnalyzer {

    public record FundingStack(
            int year,
            double netProductivityGain,
            double ubiCost,
            double gapFromPoolAlone,
            double capturableRevenue,
            double fiscalSurplus,
            double fortuneStockTax,
            double aiGdpDividend,
            double aiWealthTax,
            double flowAndOther,
            double poolCoversPctOfUbi
    ) {}

    public FundingStack analyzeFreedomDividend(int calendarYear) throws Exception {
        var scenario = new ScenarioLoader().load(Path.of("scenarios/freedom-dividend.json"));
        List<MacroState> history = new SimulationEngine(scenario).run();
        MacroState state = history.stream()
                .filter(s -> s.getProductivityMetrics() != null && s.getYear() == calendarYear + 1)
                .findFirst()
                .orElse(history.get(Math.min(1, history.size() - 1)));

        var rev = state.getRevenueBreakdown();
        double pool = state.getProductivityMetrics().getNetProductivityGain();
        double ubi = state.getUbiCost();
        double flowOther = rev.flowSurplusTax() + rev.displacementLevy()
                + rev.fundDividends() + rev.backstop() + rev.fortuneWindfallTax();

        return new FundingStack(
                calendarYear,
                pool,
                ubi,
                ubi - pool,
                rev.total(),
                rev.total() - ubi,
                rev.fortuneStockTax(),
                rev.aiGdpDividend(),
                rev.aiWealthTax(),
                flowOther,
                ubi > 0 ? pool / ubi * 100 : 0);
    }

    public FundingStack analyzeHistoricalStrongCapture(int year) {
        List<HistoricalYearResult> history = new HistoricalBackcastEngine().run();
        HistoricalYearResult r = history.stream()
                .filter(h -> h.inputs().year() == year).findFirst().orElseThrow();
        TaxPolicy.RevenueBreakdown rev = r.revenueStrongCapture();
        double pool = r.productivity().getNetProductivityGain();
        double ubi = USBaseline2024.annualCostForMonthlyUbi(1_000);
        double flowOther = rev.flowSurplusTax() + rev.displacementLevy()
                + rev.fundDividends() + rev.backstop() + rev.fortuneWindfallTax();

        return new FundingStack(
                year,
                pool,
                ubi,
                ubi - pool,
                rev.total(),
                rev.total() - ubi,
                rev.fortuneStockTax(),
                rev.aiGdpDividend(),
                rev.aiWealthTax(),
                flowOther,
                ubi > 0 ? pool / ubi * 100 : 0);
    }
}
