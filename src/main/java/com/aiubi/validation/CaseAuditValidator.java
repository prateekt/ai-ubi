package com.aiubi.validation;

import com.aiubi.data.USBaseline2024;
import com.aiubi.historical.HistoricalBackcastEngine;
import com.aiubi.historical.HistoricalYearResult;
import com.aiubi.justification.ConfidenceBandAnalyzer;
import com.aiubi.justification.UbiJustificationMeasures;
import com.aiubi.model.MacroState;
import com.aiubi.model.TaxPolicy;
import com.aiubi.simulation.ScenarioLoader;
import com.aiubi.simulation.SimulationEngine;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Internal consistency checks — every claim in the public case must pass these audits.
 */
public class CaseAuditValidator {

    public record AuditCheck(
            String id,
            String description,
            boolean passed,
            String detail
    ) {}

    public record AuditReport(
            List<AuditCheck> checks,
            int passed,
            int failed,
            boolean allPassed
    ) {}

    public AuditReport run() throws Exception {
        List<AuditCheck> checks = new ArrayList<>();

        checks.add(checkCumulativeNetGain());
        checks.add(checkGdpBaseline2024());
        checks.add(checkHumanAiRatioStressFloor());
        checks.add(checkAffordabilityIndexMath());
        checks.add(checkFreedomDividendSustainable());
        checks.add(checkConcentrationFailureNotSustainable());
        checks.add(checkLowBandStillPositive());
        checks.add(checkNetGainLessThanUbiCost2024());
        checks.add(checkStrongCaptureLabeledCounterfactual());
        checks.add(checkActualOnlyCumulative());
        checks.add(checkRevenueExceedsProductivityPool());
        checks.add(checkNorthStarExceedsCurrentGdp());

        int passed = (int) checks.stream().filter(AuditCheck::passed).count();
        return new AuditReport(checks, passed, checks.size() - passed, passed == checks.size());
    }

    /** Cumulative net gain must equal sum of annual gains. */
    private AuditCheck checkCumulativeNetGain() {
        List<HistoricalYearResult> history = new HistoricalBackcastEngine().run();
        double sum = history.stream()
                .mapToDouble(r -> r.productivity().getNetProductivityGain())
                .sum();
        double reported = history.get(history.size() - 1).cumulativeNetGainSince2020();
        double diff = Math.abs(sum - reported);
        boolean ok = diff < 1_000_000.0;
        return new AuditCheck("A1", "Cumulative net gain equals sum of annual gains",
                ok, String.format("sum=%.0f reported=%.0f diff=%.0f", sum, reported, diff));
    }

    /** 2024 historical GDP must match BEA baseline. */
    private AuditCheck checkGdpBaseline2024() {
        List<HistoricalYearResult> history = new HistoricalBackcastEngine().run();
        HistoricalYearResult y2024 = history.stream()
                .filter(r -> r.inputs().year() == 2024).findFirst().orElseThrow();
        double diff = Math.abs(y2024.inputs().gdpNominal() - USBaseline2024.GDP_NOMINAL);
        boolean ok = diff < 50_000_000_000.0; // within $50B of BEA advance estimate
        return new AuditCheck("A2", "2024 GDP matches BEA baseline",
                ok, String.format("historical=%.0f baseline=%.0f", y2024.inputs().gdpNominal(),
                        USBaseline2024.GDP_NOMINAL));
    }

    /** Even pessimistic stress band keeps human/AI ratio above 5×. */
    private AuditCheck checkHumanAiRatioStressFloor() {
        var low = new ConfidenceBandAnalyzer().analyze().get(0);
        var combined = new HistoricalBackcastEngine().run(0.5, 2.0);
        var y2024 = combined.stream().filter(r -> r.inputs().year() == 2024).findFirst().orElseThrow();
        double minRatio = Math.min(low.humanToAiRatio2024(), y2024.productivity().getHumanToAiCostRatio());
        boolean ok = minRatio >= 5.0;
        return new AuditCheck("A3", "Human/AI ratio ≥ 5× in all stress bands",
                ok, String.format("min ratio=%.2fx", minRatio));
    }

    /** Affordability index = net gain / UBI cost. */
    private AuditCheck checkAffordabilityIndexMath() {
        List<HistoricalYearResult> history = new HistoricalBackcastEngine().run();
        HistoricalYearResult y2024 = history.stream()
                .filter(r -> r.inputs().year() == 2024).findFirst().orElseThrow();
        var m = UbiJustificationMeasures.from(2024, y2024.inputs().population(),
                y2024.inputs().gdpNominal(), y2024.productivity(),
                y2024.inputs().topAiFortuneStock(), y2024.inputs().displacementFteMillions());
        double expected = m.netProductivityGain()
                / USBaseline2024.annualCostForMonthlyUbi(1_000);
        double diff = Math.abs(m.affordabilityIndex1000() - expected);
        boolean ok = diff < 0.001;
        return new AuditCheck("A4", "Affordability index arithmetic correct",
                ok, String.format("computed=%.4f expected=%.4f", m.affordabilityIndex1000(), expected));
    }

    private AuditCheck checkFreedomDividendSustainable() throws Exception {
        var scenario = new ScenarioLoader().load(Path.of("scenarios/freedom-dividend.json"));
        var history = new SimulationEngine(scenario).run();
        boolean ok = SimulationEngine.isStableFromFirstSurplus(history);
        int year = SimulationEngine.firstSustainableYear(history);
        return new AuditCheck("A5", "Freedom Dividend ($1k/mo, 78% capture) is fiscally sustainable",
                ok, "first surplus year=" + year);
    }

    private AuditCheck checkConcentrationFailureNotSustainable() throws Exception {
        var scenario = new ScenarioLoader().load(Path.of("scenarios/concentration-failure.json"));
        var history = new SimulationEngine(scenario).run();
        boolean ok = !SimulationEngine.isStableFromFirstSurplus(history);
        return new AuditCheck("A6", "Concentration Failure (10% capture) is NOT sustainable",
                ok, "cumulative gap=" + SimulationEngine.cumulativeFiscalGap(history));
    }

    private AuditCheck checkLowBandStillPositive() {
        var low = new ConfidenceBandAnalyzer().analyze().get(0);
        boolean ok = low.netGain2024() > 400_000_000_000.0 && low.humanToAiRatio2024() > 5.0;
        return new AuditCheck("A7", "Low confidence band still shows substantial surplus",
                ok, String.format("net gain=%.0f ratio=%.1fx", low.netGain2024(), low.humanToAiRatio2024()));
    }

    /** Honesty check: productivity pool alone does not fund full $1k UBI in 2024. */
    private AuditCheck checkNetGainLessThanUbiCost2024() {
        List<HistoricalYearResult> history = new HistoricalBackcastEngine().run();
        HistoricalYearResult y2024 = history.stream()
                .filter(r -> r.inputs().year() == 2024).findFirst().orElseThrow();
        double netGain = y2024.productivity().getNetProductivityGain();
        double ubiCost = USBaseline2024.annualCostForMonthlyUbi(1_000);
        boolean ok = netGain < ubiCost;
        return new AuditCheck("A8", "2024 net gain alone < $1k/mo UBI cost (wealth taxes required)",
                ok, String.format("net gain=%.0f ubi=%.0f ratio=%.0f%%",
                        netGain, ubiCost, netGain / ubiCost * 100));
    }

    /** Strong-capture historical revenue is a policy counterfactual, not observed receipts. */
    private AuditCheck checkStrongCaptureLabeledCounterfactual() {
        List<HistoricalYearResult> history = new HistoricalBackcastEngine().run();
        HistoricalYearResult y2024 = history.stream()
                .filter(r -> r.inputs().year() == 2024).findFirst().orElseThrow();
        TaxPolicy.RevenueBreakdown strong = y2024.revenueStrongCapture();
        TaxPolicy.RevenueBreakdown moderate = y2024.revenueModerateCapture();
        // Strong capture must exceed moderate (counterfactual policy effect)
        boolean ok = strong.total() > moderate.total() * 2;
        return new AuditCheck("A9", "Strong-capture revenue is policy counterfactual (>> moderate)",
                ok, String.format("moderate=%.0f strong=%.0f", moderate.total(), strong.total()));
    }

    /** Actual-only cumulative (2020–2024) computed independently. */
    private AuditCheck checkActualOnlyCumulative() {
        List<HistoricalYearResult> history = new HistoricalBackcastEngine().run();
        double actualOnly = history.stream()
                .filter(r -> "actual".equals(r.inputs().dataVintage()))
                .mapToDouble(r -> r.productivity().getNetProductivityGain())
                .sum();
        boolean ok = actualOnly > 3_000_000_000_000.0 && actualOnly < 6_000_000_000_000.0;
        return new AuditCheck("A10", "2020–2024 actual-only cumulative net gain in expected range",
                ok, String.format("actual cumulative=%.0f", actualOnly));
    }

    /** Capturable revenue under policy exceeds raw productivity pool (by design). */
    private AuditCheck checkRevenueExceedsProductivityPool() throws Exception {
        var scenario = new ScenarioLoader().load(Path.of("scenarios/freedom-dividend.json"));
        var history = new SimulationEngine(scenario).run();
        MacroState y2026 = history.stream().filter(s -> s.getYear() == 2026).findFirst().orElseThrow();
        double revenue = y2026.getCapturableRevenue();
        double pool = y2026.getProductivityMetrics().getNetProductivityGain();
        boolean ok = revenue > pool;
        return new AuditCheck("A11", "Policy revenue includes wealth taxes beyond productivity pool",
                ok, String.format("2026 revenue=%.0f pool=%.0f", revenue, pool));
    }

    /** Honesty: $250k/yr dividend for all exceeds current GDP — north star is a horizon goal. */
    private AuditCheck checkNorthStarExceedsCurrentGdp() {
        double cost = USBaseline2024.salaryDividendAnnualCost();
        boolean ok = cost > USBaseline2024.GDP_NOMINAL;
        return new AuditCheck("A12", "$250k/yr AI salary dividend cost exceeds 2024 GDP (horizon target)",
                ok, String.format("salary dividend=%.0f gdp=%.0f multiple=%.1fx",
                        cost, USBaseline2024.GDP_NOMINAL, cost / USBaseline2024.GDP_NOMINAL));
    }
}
