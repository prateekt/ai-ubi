package com.aiubi.report;

import com.aiubi.model.AIProductivityMetrics;
import com.aiubi.model.MacroState;
import com.aiubi.model.TaxPolicy;
import com.aiubi.simulation.Scenario;
import com.aiubi.simulation.SensitivityAnalyzer;
import com.aiubi.simulation.SimulationEngine;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/**
 * Generates markdown reports for README embedding.
 */
public class MarkdownReporter {

    public void writeSummary(Path outputDir, List<ScenarioResult> results) throws IOException {
        Files.createDirectories(outputDir);
        StringBuilder sb = new StringBuilder();
        sb.append("# Scenario Summary\n\n");
        sb.append("| Scenario | UBI/mo | UBI/yr | Sustainable | First Sustainable Year | Cumulative Gap | Final GDP | Trillionaire Eq. | Debt/GDP |\n");
        sb.append("|----------|--------|--------|-------------|------------------------|----------------|-----------|------------------|----------|\n");

        for (ScenarioResult r : results) {
            MacroState finalState = r.history().get(r.history().size() - 1);
            boolean sustainable = SimulationEngine.isStableFromFirstSurplus(r.history());
            int firstYear = SimulationEngine.firstSustainableYear(r.history());
            double cumGap = SimulationEngine.cumulativeFiscalGap(r.history());

            double monthlyUbi = r.scenario().getUbiPolicy().getAnnualAmount() / 12.0;
            sb.append(String.format(Locale.US,
                    "| %s | %s | %s | %s | %s | %s | %s | %.1f | %.1f%% |\n",
                    r.scenario().getName(),
                    formatMonthly(monthlyUbi),
                    formatMoney(r.scenario().getUbiPolicy().getAnnualAmount()),
                    sustainable ? "Yes" : "No",
                    firstYear > 0 ? String.valueOf(firstYear) : "N/A",
                    formatMoney(cumGap),
                    formatMoney(finalState.getEconomy().getGdp()),
                    finalState.getTrillionaireEquivalents(),
                    finalState.getDebtToGdp() * 100));
        }

        Files.writeString(outputDir.resolve("summary.md"), sb.toString());
    }

    public void writeScenarioDetail(Path outputDir, Scenario scenario, List<MacroState> history) throws IOException {
        Files.createDirectories(outputDir);
        StringBuilder sb = new StringBuilder();
        sb.append("# ").append(scenario.getName()).append("\n\n");
        sb.append(scenario.getDescription()).append("\n\n");
        sb.append("| Year | GDP | UBI Cost | Revenue | Fiscal Gap | Top AI Fortunes | Trillionaire Eq. | Unemployment | Gini | Debt/GDP |\n");
        sb.append("|------|-----|----------|---------|------------|-----------------|------------------|--------------|------|----------|\n");

        for (MacroState state : history) {
            sb.append(String.format(Locale.US,
                    "| %d | %s | %s | %s | %s | %s | %.1f | %.1f%% | %.3f | %.1f%% |\n",
                    state.getYear(),
                    formatMoney(state.getEconomy().getGdp()),
                    formatMoney(state.getUbiCost()),
                    formatMoney(state.getCapturableRevenue()),
                    formatMoney(state.getFiscalGap()),
                    formatMoney(state.getTopAiFortuneStock()),
                    state.getTrillionaireEquivalents(),
                    state.getLaborMarket().getUnemploymentRate() * 100,
                    state.getGini(),
                    state.getDebtToGdp() * 100));
        }

        String filename = scenario.getName().toLowerCase().replaceAll("[^a-z0-9]+", "-") + ".md";
        Files.writeString(outputDir.resolve(filename), sb.toString());
    }

    public void writeRevenueBreakdown(Path outputDir, Scenario scenario, List<MacroState> history) throws IOException {
        Files.createDirectories(outputDir);
        StringBuilder sb = new StringBuilder();
        sb.append("# Revenue Breakdown: ").append(scenario.getName()).append("\n\n");
        sb.append("Annual capturable revenue by funding channel.\n\n");
        sb.append("| Year | AI GDP Dividend | AI Wealth Tax | Fortune Windfall | Fortune Stock Tax | ");
        sb.append("Flow Surplus | Displacement | Sovereign Fund | Backstop | **Total** |\n");
        sb.append("|------|-----------------|---------------|------------------|-------------------|");
        sb.append("--------------|--------------|----------------|----------|----------|\n");

        for (MacroState state : history) {
            TaxPolicy.RevenueBreakdown r = state.getRevenueBreakdown();
            if (r == null) {
                continue;
            }
            sb.append(String.format(Locale.US,
                    "| %d | %s | %s | %s | %s | %s | %s | %s | %s | **%s** |\n",
                    state.getYear(),
                    formatMoney(r.aiGdpDividend()),
                    formatMoney(r.aiWealthTax()),
                    formatMoney(r.fortuneWindfallTax()),
                    formatMoney(r.fortuneStockTax()),
                    formatMoney(r.flowSurplusTax()),
                    formatMoney(r.displacementLevy()),
                    formatMoney(r.fundDividends()),
                    formatMoney(r.backstop()),
                    formatMoney(r.total())));
        }

        MacroState finalState = history.get(history.size() - 1);
        TaxPolicy.RevenueBreakdown finalR = finalState.getRevenueBreakdown();
        if (finalR != null && finalR.total() > 0) {
            sb.append("\n## Final Year Channel Share\n\n");
            sb.append("| Channel | Amount | % of Total |\n");
            sb.append("|---------|--------|------------|\n");
            appendChannelShare(sb, "AI GDP dividend", finalR.aiGdpDividend(), finalR.total());
            appendChannelShare(sb, "AI wealth tax", finalR.aiWealthTax(), finalR.total());
            appendChannelShare(sb, "Fortune windfall tax", finalR.fortuneWindfallTax(), finalR.total());
            appendChannelShare(sb, "Fortune stock tax", finalR.fortuneStockTax(), finalR.total());
            appendChannelShare(sb, "Flow surplus tax", finalR.flowSurplusTax(), finalR.total());
            appendChannelShare(sb, "Displacement levy", finalR.displacementLevy(), finalR.total());
            appendChannelShare(sb, "Sovereign fund dividends", finalR.fundDividends(), finalR.total());
            appendChannelShare(sb, "Backstop tax", finalR.backstop(), finalR.total());
        }

        String filename = scenario.getName().toLowerCase().replaceAll("[^a-z0-9]+", "-")
                + "-revenue.md";
        Files.writeString(outputDir.resolve(filename), sb.toString());
    }

    public void writeProductivityReport(Path outputDir, Scenario scenario, List<MacroState> history)
            throws IOException {
        Files.createDirectories(outputDir);
        StringBuilder sb = new StringBuilder();
        sb.append("# AI vs Human Productivity: ").append(scenario.getName()).append("\n\n");
        sb.append("Compares AI-attributed output value to the human labor cost of equivalent work.\n\n");
        sb.append("| Year | AI Output Value | Human Labor Cost | AI Operating Cost | ");
        sb.append("**Net Gain** | Human/AI Ratio | Reallocatable (UBI pool) | % of GDP |\n");
        sb.append("|------|-----------------|------------------|-------------------|");
        sb.append("------------|----------------|--------------------------|----------|\n");

        for (MacroState state : history) {
            AIProductivityMetrics m = state.getProductivityMetrics();
            if (m == null) {
                continue;
            }
            sb.append(String.format(Locale.US,
                    "| %d | %s | %s | %s | **%s** | %.1fx | %s | %.1f%% |\n",
                    state.getYear(),
                    formatMoney(m.getAiOutputValue()),
                    formatMoney(m.getHumanLaborCostEquivalent()),
                    formatMoney(m.getAiOperatingCost()),
                    formatMoney(m.getNetProductivityGain()),
                    m.getHumanToAiCostRatio(),
                    formatMoney(m.getReallocatableSurplus()),
                    m.aiShareOfGdp(state.getEconomy().getGdp()) * 100));
        }

        sb.append("\n## Key Insight\n\n");
        sb.append("**Net productivity gain** = what humans would cost minus what AI costs to run. ");
        sb.append("This is the economic surplus available for reallocation as AI UBI, before policy capture rates.\n");

        String filename = scenario.getName().toLowerCase().replaceAll("[^a-z0-9]+", "-")
                + "-productivity.md";
        Files.writeString(outputDir.resolve(filename), sb.toString());
    }

    public void writeProductivitySummary(Path outputDir, List<ScenarioResult> results) throws IOException {
        Files.createDirectories(outputDir);
        StringBuilder sb = new StringBuilder();
        sb.append("# AI Productivity Surplus Summary\n\n");
        sb.append("Cross-scenario comparison of AI output vs human labor cost equivalence.\n\n");
        sb.append("> **Net Gain** = Human Labor Cost − AI Operating Cost. ");
        sb.append("This is how much money AI *saves* the economy compared to paying humans for the same work.\n\n");

        int[] milestoneYears = {2025, 2030, 2040, 2053};
        for (int milestone : milestoneYears) {
            sb.append("## ").append(milestone).append("\n\n");
            sb.append("| Scenario | AI Output | Human Cost | AI Cost | Net Gain | Human/AI Ratio | Reallocatable |\n");
            sb.append("|----------|-----------|------------|---------|----------|----------------|---------------|\n");

            for (ScenarioResult r : results) {
                MacroState state = findYear(r.history(), milestone);
                if (state == null) {
                    continue;
                }
                AIProductivityMetrics m = state.getProductivityMetrics();
                if (m == null) {
                    continue;
                }
                sb.append(String.format(Locale.US,
                        "| %s | %s | %s | %s | %s | %.1fx | %s |\n",
                        r.scenario().getName(),
                        formatMoney(m.getAiOutputValue()),
                        formatMoney(m.getHumanLaborCostEquivalent()),
                        formatMoney(m.getAiOperatingCost()),
                        formatMoney(m.getNetProductivityGain()),
                        m.getHumanToAiCostRatio(),
                        formatMoney(m.getReallocatableSurplus())));
            }
            sb.append("\n");
        }

        Files.writeString(outputDir.resolve("productivity-summary.md"), sb.toString());
    }

    public void writeRevenueSummary(Path outputDir, List<ScenarioResult> results) throws IOException {
        Files.createDirectories(outputDir);
        StringBuilder sb = new StringBuilder();
        sb.append("# Revenue Channel Summary\n\n");
        sb.append("Capturable revenue by channel at key milestones.\n\n");

        int[] milestoneYears = {2025, 2030, 2040, 2053};
        for (int milestone : milestoneYears) {
            sb.append("## ").append(milestone).append("\n\n");
            sb.append("| Scenario | GDP Dividend | Wealth Tax | Fortune Taxes | Flow/Other | **Total** |\n");
            sb.append("|----------|--------------|------------|---------------|------------|----------|\n");

            for (ScenarioResult r : results) {
                MacroState state = findYear(r.history(), milestone);
                if (state == null || state.getRevenueBreakdown() == null) {
                    continue;
                }
                TaxPolicy.RevenueBreakdown rev = state.getRevenueBreakdown();
                double fortuneTaxes = rev.fortuneWindfallTax() + rev.fortuneStockTax();
                double flowOther = rev.flowSurplusTax() + rev.displacementLevy()
                        + rev.fundDividends() + rev.backstop();
                sb.append(String.format(Locale.US,
                        "| %s | %s | %s | %s | %s | **%s** |\n",
                        r.scenario().getName(),
                        formatMoney(rev.aiGdpDividend()),
                        formatMoney(rev.aiWealthTax()),
                        formatMoney(fortuneTaxes),
                        formatMoney(flowOther),
                        formatMoney(rev.total())));
            }
            sb.append("\n");
        }

        Files.writeString(outputDir.resolve("revenue-summary.md"), sb.toString());
    }

    private static MacroState findYear(List<MacroState> history, int year) {
        return history.stream()
                .filter(s -> s.getYear() == year)
                .findFirst()
                .orElse(null);
    }

    private static void appendChannelShare(StringBuilder sb, String name, double amount, double total) {
        sb.append(String.format(Locale.US, "| %s | %s | %.1f%% |\n",
                name, formatMoney(amount), total > 0 ? amount / total * 100 : 0));
    }

    public void writeSensitivityReport(Path outputDir, List<SensitivityAnalyzer.SensitivityResult> results) throws IOException {
        Files.createDirectories(outputDir);
        StringBuilder sb = new StringBuilder();
        sb.append("# Sensitivity Analysis: Capture Rate vs UBI Level\n\n");
        sb.append("Fixed: productivity growth = 4%/yr, displacement = 2%/yr\n\n");

        double[] ubiLevels = {12_000, 15_060, 18_000, 24_000, 30_000, 36_000};
        double[] captureRates = {0.20, 0.30, 0.40, 0.50, 0.60, 0.70, 0.80};

        sb.append("| Capture \\ UBI |");
        for (double ubi : ubiLevels) {
            sb.append(" $").append((int) (ubi / 12 / 1000)).append("k/mo |");
        }
        sb.append("\n|---------------|");
        for (int i = 0; i < ubiLevels.length; i++) {
            sb.append("----------|");
        }
        sb.append("\n");

        for (double capture : captureRates) {
            sb.append(String.format(Locale.US, "| %.0f%% |", capture * 100));
            for (double ubi : ubiLevels) {
                boolean sustainable = results.stream()
                        .filter(r -> Math.abs(r.captureRate() - capture) < 0.001)
                        .filter(r -> Math.abs(r.ubiAnnualAmount() - ubi) < 0.001)
                        .filter(r -> Math.abs(r.productivityGrowthRate() - 0.04) < 0.001)
                        .findFirst()
                        .map(SensitivityAnalyzer.SensitivityResult::sustainable)
                        .orElse(false);
                sb.append(sustainable ? " Yes |" : " No |");
            }
            sb.append("\n");
        }

        sb.append("\n## Full Sensitivity Grid (first sustainable year)\n\n");
        sb.append("| Prod Growth | Capture | UBI/yr | Sustainable | First Year | Cum. Gap |\n");
        sb.append("|-------------|---------|--------|-------------|------------|----------|\n");

        for (SensitivityAnalyzer.SensitivityResult r : results) {
            sb.append(String.format(Locale.US,
                    "| %.0f%% | %.0f%% | $%,.0f | %s | %s | %s |\n",
                    r.productivityGrowthRate() * 100,
                    r.captureRate() * 100,
                    r.ubiAnnualAmount(),
                    r.sustainable() ? "Yes" : "No",
                    r.firstSustainableYear() > 0 ? String.valueOf(r.firstSustainableYear()) : "N/A",
                    formatMoney(r.cumulativeFiscalGap())));
        }

        Files.writeString(outputDir.resolve("capture_vs_ubi.md"), sb.toString());
    }

    public void updateReadmeResultsBlock(Path readmePath, Path summaryPath) throws IOException {
        if (!Files.exists(readmePath) || !Files.exists(summaryPath)) {
            return;
        }
        String readme = Files.readString(readmePath);
        String summary = Files.readString(summaryPath);

        String startMarker = "<!-- RESULTS:START -->";
        String endMarker = "<!-- RESULTS:END -->";

        int start = readme.indexOf(startMarker);
        int end = readme.indexOf(endMarker);

        if (start >= 0 && end > start) {
            String updated = readme.substring(0, start + startMarker.length())
                    + "\n\n" + summary + "\n"
                    + readme.substring(end);
            Files.writeString(readmePath, updated);
        }
    }

    private static String formatMonthly(double monthlyAmount) {
        if (monthlyAmount <= 0) {
            return "$0";
        }
        return String.format(Locale.US, "$%,.0f", monthlyAmount);
    }

    private static String formatMoney(double amount) {
        if (Math.abs(amount) >= 1_000_000_000_000.0) {
            return String.format(Locale.US, "$%.2fT", amount / 1_000_000_000_000.0);
        } else if (Math.abs(amount) >= 1_000_000_000.0) {
            return String.format(Locale.US, "$%.2fB", amount / 1_000_000_000.0);
        } else if (Math.abs(amount) >= 1_000_000.0) {
            return String.format(Locale.US, "$%.1fM", amount / 1_000_000.0);
        } else {
            return String.format(Locale.US, "$%,.0f", amount);
        }
    }

    public record ScenarioResult(Scenario scenario, List<MacroState> history) {}
}
