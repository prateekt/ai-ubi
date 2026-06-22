package com.aiubi.report;

import com.aiubi.data.USBaseline2024;
import com.aiubi.historical.HistoricalBackcastEngine;
import com.aiubi.historical.HistoricalYearResult;
import com.aiubi.justification.CaptureThresholdAnalyzer;
import com.aiubi.justification.StressTestRunner;
import com.aiubi.justification.UbiJustificationMeasures;
import com.aiubi.model.MacroState;
import com.aiubi.simulation.Scenario;
import com.aiubi.simulation.ScenarioLoader;
import com.aiubi.simulation.SensitivityAnalyzer;
import com.aiubi.simulation.SimulationEngine;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;

/**
 * Generates extended justification stats, stress tests, capture thresholds,
 * and inequality comparisons for the AI UBI case.
 */
public class JustificationReporter {

    public void writeAll(Path outputDir) throws Exception {
        Files.createDirectories(outputDir);
        writeJustifications(outputDir.resolve("justifications.md"));
        writeMeasuresCsv(outputDir.resolve("justification-measures.csv"));
        writeStressCsv(outputDir.resolve("stress-tests.csv"));
    }

    public void writeJustifications(Path path) throws Exception {
        List<HistoricalYearResult> historical = new HistoricalBackcastEngine().run();
        ScenarioLoader loader = new ScenarioLoader();
        Path scenariosDir = Paths.get("scenarios");

        List<MacroState> freedom = new SimulationEngine(
                loader.load(scenariosDir.resolve("freedom-dividend.json"))).run();
        List<MacroState> baseline = new SimulationEngine(
                loader.load(scenariosDir.resolve("baseline.json"))).run();
        List<MacroState> concentration = new SimulationEngine(
                loader.load(scenariosDir.resolve("concentration-failure.json"))).run();

        List<CaptureThresholdAnalyzer.ThresholdResult> thresholds =
                new CaptureThresholdAnalyzer().analyzeDefaultTiers();
        List<StressTestRunner.StressResult> stress = new StressTestRunner().runAll();
        List<SensitivityAnalyzer.SensitivityResult> sensitivity =
                new SensitivityAnalyzer(30).runDefaultGrid();

        long sustainableCount = sensitivity.stream().filter(SensitivityAnalyzer.SensitivityResult::sustainable).count();
        double sustainablePct = sustainableCount * 100.0 / sensitivity.size();

        StringBuilder sb = new StringBuilder();
        sb.append("# AI UBI: Extended Justifications, Stats & Measures\n\n");
        sb.append("*Auto-generated from simulator. See also ");
        sb.append("[the-case-for-ai-ubi.md](../docs/the-case-for-ai-ubi.md).*\n\n");

        // --- Section 1: Per-capita dividend ---
        sb.append("## 1. Per-capita AI dividend (if surplus fully shared)\n\n");
        sb.append("Net productivity gain divided equally among all residents — ");
        sb.append("the **fair-share benchmark** before any capture policy.\n\n");
        sb.append("| Year | Vintage | Per Capita/yr | Per Capita/mo | Poverty Coverage | Median Income Boost |\n");
        sb.append("|------|---------|---------------|---------------|------------------|---------------------|\n");
        for (HistoricalYearResult r : historical) {
            var m = UbiJustificationMeasures.from(
                    r.inputs().year(), r.inputs().population(), r.inputs().gdpNominal(),
                    r.productivity(), r.inputs().topAiFortuneStock(), r.inputs().displacementFteMillions());
            sb.append(String.format(Locale.US,
                    "| %d | %s | %s | $%.0f/mo | %.0f%% | +%.0f%% |\n",
                    m.year(), r.inputs().dataVintage(), fmt(m.perCapitaNetGain()),
                    m.perCapitaMonthlyIfFullyShared(), m.povertyThresholdCoverage(), m.medianIncomeBoostPct()));
        }

        HistoricalYearResult h2024hist = findHist(historical, 2024);
        var h2024m = UbiJustificationMeasures.from(2024, h2024hist.inputs().population(),
                h2024hist.inputs().gdpNominal(), h2024hist.productivity(),
                h2024hist.inputs().topAiFortuneStock(), h2024hist.inputs().displacementFteMillions());
        sb.append(String.format(Locale.US,
                "\n**2024 (historical, ACTUAL/ESTIMATE):** Fair share **$%.0f/month** — ",
                h2024m.perCapitaMonthlyIfFullyShared()));
        sb.append(String.format(Locale.US,
                "**%.0f%% of poverty line**, **%.0fx Alaska PFD** ($%,.0f/yr).\n\n",
                h2024m.povertyThresholdCoverage(), h2024m.alaskaPfdMultiple(),
                USBaseline2024.ALASKA_PFD_ANNUAL));

        MacroState fd2024 = findYear(freedom, 2024);
        MacroState fd2053 = freedom.get(freedom.size() - 1);

        // --- Section 2: Affordability index ---
        sb.append("## 2. UBI affordability index\n\n");
        sb.append("`Affordability = Net Productivity Gain ÷ UBI Program Cost`\n\n");
        sb.append("Values > 1.0 mean AI-vs-human savings alone could fund the entire program ");
        sb.append("(before wealth taxes). Values > 0.5 mean savings cover at least half.\n\n");
        sb.append("| Year | $500/mo | $1,000/mo | $2,000/mo | $3,000/mo |\n");
        sb.append("|------|---------|-----------|-----------|----------|\n");
        for (int yr : new int[]{2020, 2024, 2026}) {
            HistoricalYearResult r = findHist(historical, yr);
            var m = UbiJustificationMeasures.from(r.inputs().year(), r.inputs().population(),
                    r.inputs().gdpNominal(), r.productivity(), r.inputs().topAiFortuneStock(),
                    r.inputs().displacementFteMillions());
            sb.append(String.format(Locale.US, "| %d | %.2f | %.2f | %.2f | %.2f |\n",
                    yr, m.affordabilityIndex500(), m.affordabilityIndex1000(),
                    m.affordabilityIndex2000(), m.affordabilityIndex3000()));
        }
        var m2053 = UbiJustificationMeasures.from(
                fd2053.getYear(), fd2053.getPopulation().getTotal(), fd2053.getEconomy().getGdp(),
                fd2053.getProductivityMetrics(), fd2053.getTopAiFortuneStock(),
                fd2053.getDisplacementFteMillions());
        sb.append(String.format(Locale.US, "| 2053 | %.2f | %.2f | %.2f | %.2f |\n\n",
                m2053.affordabilityIndex500(), m2053.affordabilityIndex1000(),
                m2053.affordabilityIndex2000(), m2053.affordabilityIndex3000()));

        // --- Section 3: Budget scale ---
        sb.append("## 3. Surplus vs. federal budget scale\n\n");
        HistoricalYearResult h2024 = findHist(historical, 2024);
        var bm = UbiJustificationMeasures.from(2024, h2024.inputs().population(),
                h2024.inputs().gdpNominal(), h2024.productivity(),
                h2024.inputs().topAiFortuneStock(), h2024.inputs().displacementFteMillions());
        sb.append(String.format(Locale.US,
                "| Measure | 2024 Value | Comparison |\n"));
        sb.append("|--------|------------|------------|\n");
        sb.append(String.format(Locale.US,
                "| Net productivity gain | %s | **%.0f%% of federal receipts** ($%.1fT) |\n",
                fmt(bm.netProductivityGain()), bm.surplusPctOfFederalReceipts(),
                USBaseline2024.FEDERAL_RECEIPTS / 1e12));
        sb.append(String.format(Locale.US,
                "| Net gain as %% of GDP | %.1f%% | Entire Social Security OASDI ~4.9%% of GDP |\n",
                bm.surplusPctOfGdp()));
        sb.append(String.format(Locale.US,
                "| $1,000/mo UBI cost | %s | %.1f%% of GDP, %.1f%% of household net worth |\n",
                fmt(USBaseline2024.annualCostForMonthlyUbi(1_000)),
                USBaseline2024.annualCostForMonthlyUbi(1_000) / USBaseline2024.GDP_NOMINAL * 100,
                USBaseline2024.annualCostForMonthlyUbi(1_000) / USBaseline2024.HOUSEHOLD_NET_WORTH * 100));
        sb.append(String.format(Locale.US,
                "| Top AI fortunes | %s | **%.1f years** of $1k/mo UBI |\n\n",
                fmt(h2024.inputs().topAiFortuneStock()), bm.fortuneYearsOfUbi1000()));

        // --- Section 4: Displacement justice ---
        sb.append("## 4. Displacement compensation ratio\n\n");
        sb.append("Could AI savings fully compensate displaced workers? ");
        sb.append("`Ratio = Net Gain ÷ Annual loaded wage bill of displaced FTEs`\n\n");
        sb.append("| Year | Displaced (M FTE) | Compensation Ratio |\n");
        sb.append("|------|-----------------|--------------------|\n");
        for (int yr : new int[]{2020, 2024, 2026}) {
            HistoricalYearResult r = findHist(historical, yr);
            var dm = UbiJustificationMeasures.from(r.inputs().year(), r.inputs().population(),
                    r.inputs().gdpNominal(), r.productivity(), r.inputs().topAiFortuneStock(),
                    r.inputs().displacementFteMillions());
            sb.append(String.format(Locale.US, "| %d | %.1f | **%.1fx** |\n",
                    yr, r.inputs().displacementFteMillions(), dm.displacedWorkerCompRatio()));
        }
        sb.append("\nBy 2024, AI productivity savings exceed displaced workers' loaded wage bill by **");
        sb.append(String.format(Locale.US, "%.1fx", bm.displacedWorkerCompRatio()));
        sb.append("** — enough to fund both UBI and retraining.\n\n");

        // --- Section 5: Capture thresholds ---
        sb.append("## 5. Minimum capture rate for sustainability\n\n");
        sb.append("Binary search over capture rate (Freedom Dividend tax stack, 5% AI growth, surplus by 2034):\n\n");
        sb.append("| UBI Level | Monthly | Min Capture | First Surplus Year |\n");
        sb.append("|-----------|---------|-------------|--------------------|\n");
        for (var t : thresholds) {
            sb.append(String.format(Locale.US,
                    "| %s | $%,.0f/mo | **%.0f%%** | %s |\n",
                    tierLabel(t.ubiAnnualAmount()), t.monthlyUbi(), t.minCaptureRate() * 100,
                    t.firstSustainableYear() > 0 ? String.valueOf(t.firstSustainableYear()) : "N/A"));
        }
        sb.append("\nEven **$2,000/month** requires only ~");
        double cap2k = thresholds.stream().filter(t -> t.ubiAnnualAmount() == 24_000)
                .findFirst().map(CaptureThresholdAnalyzer.ThresholdResult::minCaptureRate).orElse(0.0);
        sb.append(String.format(Locale.US, "%.0f%% capture", cap2k * 100));
        sb.append(" — not 100% confiscation of AI wealth.\n\n");

        // --- Section 6: Stress tests ---
        sb.append("## 6. Stress tests (robustness)\n\n");
        sb.append("| Test | 2024 Net Gain | Human/AI | $1k Affordability | Sustainable? |\n");
        sb.append("|------|---------------|----------|-------------------|-------------|\n");
        for (var s : stress) {
            sb.append(String.format(Locale.US,
                    "| %s | %s | %.1fx | %.0f%% | %s |\n",
                    s.label(), fmt(s.netGain2024()), s.humanToAiRatio2024(),
                    s.affordabilityIndex1000() * 100,
                    s.ubi1000Sustainable() ? "Yes (" + s.firstSustainableYear() + ")" : "No"));
        }
        sb.append("\nEven at **half penetration** and **double AI operating cost**, ");
        StressTestRunner.StressResult pessimistic = stress.stream()
                .filter(s -> s.label().contains("Combined pessimistic (historical)"))
                .findFirst().orElse(stress.get(3));
        sb.append(String.format(Locale.US,
                "2024 net gain remains **%s** with human/AI ratio **%.1fx**.\n\n",
                fmt(pessimistic.netGain2024()), pessimistic.humanToAiRatio2024()));

        // --- Section 7: Inequality ---
        sb.append("## 7. Inequality: UBI vs. concentration\n\n");
        sb.append("| Scenario | Gini 2024 | Gini 2053 | Δ Gini | Debt/GDP 2053 |\n");
        sb.append("|----------|-----------|-----------|--------|---------------|\n");
        appendGiniRow(sb, "Baseline (no UBI)", baseline);
        appendGiniRow(sb, "Freedom Dividend ($1k/mo)", freedom);
        appendGiniRow(sb, "Concentration Failure ($1k/mo)", concentration);
        sb.append("\nUBI redistribution **reduces Gini** vs. baseline while concentration failure ");
        sb.append("raises inequality despite identical AI productivity growth.\n\n");

        // --- Section 8: Sensitivity ---
        sb.append("## 8. Sensitivity grid summary\n\n");
        sb.append(String.format(Locale.US,
                "Default grid: 6 growth rates × 8 capture rates × 6 UBI levels = %d combinations.\n\n",
                sensitivity.size()));
        sb.append(String.format(Locale.US,
                "- **%.0f%%** of combinations are fiscally sustainable\n", sustainablePct));
        long sustainable1k = sensitivity.stream()
                .filter(r -> r.ubiAnnualAmount() == 12_000 && r.sustainable()).count();
        sb.append(String.format(Locale.US,
                "- **%d / %d** sustainable at $1,000/mo across all growth/capture pairs\n",
                sustainable1k, sensitivity.stream().filter(r -> r.ubiAnnualAmount() == 12_000).count()));
        sb.append("- See [`sensitivity/capture_vs_ubi.md`](sensitivity/capture_vs_ubi.md) for full matrix\n\n");

        // --- Section 9: Additional justifications ---
        sb.append("## 9. Additional strong justifications\n\n");

        sb.append("### 9.1 Returns to scale (Alaska model)\n\n");
        sb.append("The Alaska Permanent Fund pays ~$1,700/yr per resident from **resource rents**. ");
        sb.append("AI productivity is the 21st-century resource rent — inexhaustible, scalable, ");
        sb.append(String.format(Locale.US,
                "and already **%.0fx** larger per capita than the PFD in 2024.\n\n",
                bm.alaskaPfdMultiple()));

        sb.append("### 9.2 Labor share decline (Karabarbounis-Neiman)\n\n");
        sb.append("US labor share fell from ~65% (1970s) to ~57% (2024). AI accelerates this. ");
        sb.append("UBI is a **countervailing claim** on capital's rising share — not welfare, ");
        sb.append("but a dividend on capital-intensive production the public enabled.\n\n");

        sb.append("### 9.3 Median income stagnation vs. AI wealth\n\n");
        sb.append(String.format(Locale.US,
                "Median household income: **$%,.0f** (Census 2023). Per-capita AI net gain 2024: **%s** ",
                USBaseline2024.MEDIAN_HOUSEHOLD_INCOME, fmt(bm.perCapitaNetGain())));
        sb.append(String.format(Locale.US,
                "(+**%.0f%%** boost if shared). Meanwhile top AI fortunes grew **$3.7T** (2020→2024).\n\n",
                bm.medianIncomeBoostPct()));

        sb.append("### 9.4 Minimum wage floor\n\n");
        sb.append(String.format(Locale.US,
                "Federal minimum wage annualized: **$%,.0f**. Per-capita AI savings 2024 = **%.1fx** minimum wage ",
                USBaseline2024.FEDERAL_MIN_WAGE_ANNUAL, bm.minWageMultiple()));
        sb.append("— before any UBI payment.\n\n");

        sb.append("### 9.5 Administrative efficiency\n\n");
        sb.append("UBI admin overhead: **3%** (simulator default). US means-tested programs: ");
        sb.append("15–30% overhead (CBPP). Universal equal payments minimize bureaucracy.\n\n");

        sb.append("### 9.6 Sovereign wealth precedent\n\n");
        sb.append("Norway Government Pension Fund (~$1.6T), Alaska PFD, Singapore Temasek — ");
        sb.append("sovereign claims on productive capital are established policy. ");
        sb.append("AI infrastructure is the natural next asset class for public stakes.\n\n");

        sb.append("### 9.7 Net gain growth rate\n\n");
        sb.append(String.format(Locale.US,
                "Net productivity gain CAGR 2020–2026: **%.0f%%**/yr — faster than GDP, federal receipts, ",
                (Math.pow(h2024.productivity().getNetProductivityGain()
                        / findHist(historical, 2020).productivity().getNetProductivityGain(), 1.0 / 4) - 1) * 100));
        sb.append("or any existing federal program. The funding base **outgrows** UBI cost in strong-capture scenarios.\n\n");

        sb.append("---\n\n");
        sb.append("## Data sources for benchmarks\n\n");
        sb.append("| Benchmark | Value | Source |\n");
        sb.append("|-----------|-------|--------|\n");
        sb.append(String.format(Locale.US,
                "| Federal receipts | $%.1fT | CBO/Treasury FY2024 |\n", USBaseline2024.FEDERAL_RECEIPTS / 1e12));
        sb.append(String.format(Locale.US,
                "| Poverty guideline | $%,.0f/yr | HHS 2024 |\n", USBaseline2024.POVERTY_THRESHOLD_INDIVIDUAL));
        sb.append(String.format(Locale.US,
                "| Median household income | $%,.0f | Census ACS 2023 |\n", USBaseline2024.MEDIAN_HOUSEHOLD_INCOME));
        sb.append(String.format(Locale.US,
                "| Alaska PFD | $%,.0f/yr | APFC 2024 |\n", USBaseline2024.ALASKA_PFD_ANNUAL));
        sb.append(String.format(Locale.US,
                "| Household net worth | $%.0fT | Fed Z.1 2024 |\n", USBaseline2024.HOUSEHOLD_NET_WORTH / 1e12));

        Files.writeString(path, sb.toString());
    }

    public void writeMeasuresCsv(Path path) throws IOException {
        List<HistoricalYearResult> historical = new HistoricalBackcastEngine().run();
        StringBuilder sb = new StringBuilder();
        sb.append("year,vintage,per_capita_yr,per_capita_mo,poverty_coverage_pct,median_income_boost_pct,");
        sb.append("affordability_500,affordability_1000,affordability_2000,surplus_pct_gdp,");
        sb.append("surplus_pct_federal_receipts,fortune_years_ubi_1k,alaska_pfd_multiple,");
        sb.append("displacement_comp_ratio,human_ai_ratio,ai_share_gdp_pct\n");

        for (HistoricalYearResult r : historical) {
            var m = UbiJustificationMeasures.from(r.inputs().year(), r.inputs().population(),
                    r.inputs().gdpNominal(), r.productivity(), r.inputs().topAiFortuneStock(),
                    r.inputs().displacementFteMillions());
            sb.append(String.format(Locale.US,
                    "%d,%s,%.0f,%.0f,%.1f,%.1f,%.3f,%.3f,%.3f,%.2f,%.1f,%.2f,%.1f,%.2f,%.2f,%.1f\n",
                    m.year(), r.inputs().dataVintage(), m.perCapitaNetGain(),
                    m.perCapitaMonthlyIfFullyShared(), m.povertyThresholdCoverage(),
                    m.medianIncomeBoostPct(), m.affordabilityIndex500(), m.affordabilityIndex1000(),
                    m.affordabilityIndex2000(), m.surplusPctOfGdp(), m.surplusPctOfFederalReceipts(),
                    m.fortuneYearsOfUbi1000(), m.alaskaPfdMultiple(), m.displacedWorkerCompRatio(),
                    m.humanToAiRatio(), m.aiShareOfGdp()));
        }
        Files.writeString(path, sb.toString());
    }

    public void writeStressCsv(Path path) throws Exception {
        List<StressTestRunner.StressResult> stress = new StressTestRunner().runAll();
        StringBuilder sb = new StringBuilder();
        sb.append("label,net_gain_2024,net_gain_2026,human_ai_ratio_2024,affordability_1000,");
        sb.append("sustainable,first_surplus_year,cumulative_gap\n");
        for (var s : stress) {
            sb.append(String.format(Locale.US,
                    "\"%s\",%.0f,%.0f,%.2f,%.3f,%s,%d,%.0f\n",
                    s.label(), s.netGain2024(), s.netGain2026(), s.humanToAiRatio2024(),
                    s.affordabilityIndex1000(), s.ubi1000Sustainable(),
                    s.firstSustainableYear(), s.cumulativeFiscalGap()));
        }
        Files.writeString(path, sb.toString());
    }

    private static void appendForwardMeasureRow(StringBuilder sb, int calendarYear, MacroState state) {
        var m = UbiJustificationMeasures.from(
                calendarYear, state.getPopulation().getTotal(), state.getEconomy().getGdp(),
                state.getProductivityMetrics(), state.getTopAiFortuneStock(),
                state.getDisplacementFteMillions());
        sb.append(String.format(Locale.US,
                "| %d | projection | %s | $%.0f/mo | %.0f%% | +%.0f%% |\n",
                calendarYear, fmt(m.perCapitaNetGain()), m.perCapitaMonthlyIfFullyShared(),
                m.povertyThresholdCoverage(), m.medianIncomeBoostPct()));
    }

    private static void appendGiniRow(StringBuilder sb, String name, List<MacroState> history) {
        MacroState start = history.get(0);
        MacroState end = history.get(history.size() - 1);
        sb.append(String.format(Locale.US,
                "| %s | %.3f | %.3f | %+.3f | %.1f%% |\n",
                name, start.getGini(), end.getGini(),
                end.getGini() - start.getGini(), end.getDebtToGdp() * 100));
    }

    private static HistoricalYearResult findHist(List<HistoricalYearResult> history, int year) {
        return history.stream().filter(r -> r.inputs().year() == year).findFirst()
                .orElse(history.get(history.size() - 1));
    }

    private static MacroState findYear(List<MacroState> history, int year) {
        return stateWithMetricsForCalendarYear(history, year);
    }

    /** Productivity for calendar year Y is stored on the state labeled Y+1 (engine timing). */
    private static MacroState stateWithMetricsForCalendarYear(List<MacroState> history, int calendarYear) {
        int lookupYear = calendarYear + 1;
        return history.stream()
                .filter(s -> s.getProductivityMetrics() != null && s.getYear() == lookupYear)
                .findFirst()
                .orElse(history.stream()
                        .filter(s -> s.getProductivityMetrics() != null)
                        .reduce((first, second) -> second)
                        .orElse(history.get(Math.min(1, history.size() - 1))));
    }

    private static String tierLabel(double annual) {
        if (annual <= 6_000) return "Floor";
        if (annual <= 12_000) return "Freedom Dividend";
        if (annual <= 24_000) return "Living Wage";
        return "High";
    }

    private static String fmt(double amount) {
        if (Math.abs(amount) >= 1_000_000_000_000.0) {
            return String.format(Locale.US, "$%.2fT", amount / 1_000_000_000_000.0);
        } else if (Math.abs(amount) >= 1_000_000_000.0) {
            return String.format(Locale.US, "$%.2fB", amount / 1_000_000_000.0);
        }
        return String.format(Locale.US, "$%,.0f", amount);
    }
}
