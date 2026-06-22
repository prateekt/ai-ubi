package com.aiubi.report;

import com.aiubi.data.HistoricalUSData2020_2026;
import com.aiubi.historical.HistoricalBackcastEngine;
import com.aiubi.historical.HistoricalYearResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/**
 * Writes historical backcast trend reports (2020–2026).
 */
public class HistoricalTrendReporter {

    public void writeAll(Path outputDir, List<HistoricalYearResult> results) throws IOException {
        Files.createDirectories(outputDir);
        writeTrendsReport(outputDir.resolve("2020-2026-trends.md"), results);
        writeSourcesReport(outputDir.resolve("2020-2026-sources.md"), results);
        writeCsv(outputDir.resolve("2020-2026-trends.csv"), results);
    }

    public void writeTrendsReport(Path path, List<HistoricalYearResult> results) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("# AI Productivity & Revenue Trends: 2020–2026\n\n");
        sb.append("Historical backcast using cited US macro data and the same AI-vs-human ");
        sb.append("equations as the forward simulator. See ");
        sb.append("[historical-methodology.md](../docs/historical-methodology.md) for methods and citations.\n\n");

        sb.append("## Summary\n\n");
        HistoricalYearResult first = results.get(0);
        HistoricalYearResult last = results.get(results.size() - 1);
        sb.append(String.format(Locale.US,
                "- **AI output value** grew from %s (2020) to %s (2026) — **%.0f%%** total increase\n",
                fmt(first.productivity().getAiOutputValue()),
                fmt(last.productivity().getAiOutputValue()),
                (last.productivity().getAiOutputValue() / first.productivity().getAiOutputValue() - 1) * 100));
        sb.append(String.format(Locale.US,
                "- **Net productivity gain** (human cost − AI cost) grew from %s to %s — cumulative **%s** since 2020\n",
                fmt(first.productivity().getNetProductivityGain()),
                fmt(last.productivity().getNetProductivityGain()),
                fmt(last.cumulativeNetGainSince2020())));
        sb.append(String.format(Locale.US,
                "- **Capturable revenue** at strong-capture policy: %s (2020) → %s (2026)\n",
                fmt(first.revenueStrongCapture().total()),
                fmt(last.revenueStrongCapture().total())));
        sb.append(String.format(Locale.US,
                "- **Top AI fortunes**: %s (2020) → %s (2026)\n\n",
                fmt(first.inputs().topAiFortuneStock()),
                fmt(last.inputs().topAiFortuneStock())));

        sb.append("## Year-by-Year: AI vs Human Productivity\n\n");
        sb.append("| Year | Vintage | GDP | AI Pen. | AI Output | Human Cost | AI Cost | ");
        sb.append("**Net Gain** | YoY Gain | Human/AI | Cumul. Gain |\n");
        sb.append("|------|---------|-----|---------|-----------|------------|---------|");
        sb.append("------------|----------|----------|-------------|\n");

        for (HistoricalYearResult r : results) {
            var p = r.productivity();
            var in = r.inputs();
            sb.append(String.format(Locale.US,
                    "| %d | %s | %s | %.0f%% | %s | %s | %s | **%s** | %s | %.1fx | %s |\n",
                    in.year(),
                    in.dataVintage(),
                    fmt(in.gdpNominal()),
                    in.aiPenetration() * 100,
                    fmt(p.getAiOutputValue()),
                    fmt(p.getHumanLaborCostEquivalent()),
                    fmt(p.getAiOperatingCost()),
                    fmt(p.getNetProductivityGain()),
                    in.year() == 2020 ? "—" : String.format(Locale.US, "%+.0f%%", r.netGainYoYGrowth() * 100),
                    p.getHumanToAiCostRatio(),
                    fmt(r.cumulativeNetGainSince2020())));
        }

        sb.append("\n## Year-by-Year: Capturable Revenue\n\n");
        sb.append("Two policy counterfactuals on the same underlying surplus:\n");
        sb.append(String.format(Locale.US,
                "- **Moderate capture (%.0f%%)** — approximates observed US tech surplus retention\n",
                HistoricalBackcastEngine.MODERATE_CAPTURE * 100));
        sb.append(String.format(Locale.US,
                "- **Strong capture (%.0f%%)** — Freedom Dividend–style full AI wealth capture\n\n",
                HistoricalBackcastEngine.STRONG_CAPTURE * 100));

        sb.append("| Year | Mod. Revenue | Strong Revenue | Fortune Stock Tax | GDP Dividend | ");
        sb.append("$1k/mo UBI Cost | Surplus @ Strong |\n");
        sb.append("|------|--------------|----------------|-------------------|--------------|");
        sb.append("----------------|------------------|\n");

        for (HistoricalYearResult r : results) {
            double ubi1k = r.inputs().population() * 12_000.0 * 1.03;
            double surplus = r.revenueStrongCapture().total() - ubi1k;
            var strong = r.revenueStrongCapture();
            double fortuneTax = strong.fortuneStockTax() + strong.fortuneWindfallTax();
            sb.append(String.format(Locale.US,
                    "| %d | %s | %s | %s | %s | %s | %s |\n",
                    r.inputs().year(),
                    fmt(r.revenueModerateCapture().total()),
                    fmt(strong.total()),
                    fmt(fortuneTax),
                    fmt(strong.aiGdpDividend()),
                    fmt(ubi1k),
                    fmt(surplus)));
        }

        sb.append("\n## Key Inflection Points\n\n");
        sb.append("1. **2023** — ChatGPT-era generative AI: penetration jumps to 16%; net gain reaches **$1.14T/yr**\n");
        sb.append("2. **2024** — Mag 7 / NVIDIA AI rally: top fortunes reach **$5.5T**; strong-capture revenue crosses **$4.8T**\n");
        sb.append("3. **2025–2026** — Projected: AI output exceeds **$3T/yr**; cumulative surplus since 2020 exceeds **$8T**\n");

        Files.writeString(path, sb.toString());
    }

    public void writeSourcesReport(Path path, List<HistoricalYearResult> results) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("# Historical Data Sources: 2020–2026\n\n");
        sb.append("| Year | Vintage | GDP | Population | AI Pen. | Top Fortunes | Sources |\n");
        sb.append("|------|---------|-----|------------|---------|--------------|----------|\n");
        for (HistoricalYearResult r : results) {
            var in = r.inputs();
            sb.append(String.format(Locale.US,
                    "| %d | %s | %s | %,d | %.0f%% | %s | %s |\n",
                    in.year(), in.dataVintage(), fmt(in.gdpNominal()), in.population(),
                    in.aiPenetration() * 100, fmt(in.topAiFortuneStock()), in.primarySources()));
        }
        Files.writeString(path, sb.toString());
    }

    public void writeCsv(Path path, List<HistoricalYearResult> results) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("year,data_vintage,gdp,population,ai_penetration,top_ai_fortunes,");
        sb.append("ai_output_value,human_labor_cost,ai_operating_cost,net_productivity_gain,");
        sb.append("human_ai_ratio,cumulative_net_gain,revenue_moderate,revenue_strong,");
        sb.append("ai_output_yoy,net_gain_yoy\n");

        for (HistoricalYearResult r : results) {
            var in = r.inputs();
            var p = r.productivity();
            sb.append(String.format(Locale.US,
                    "%d,%s,%.0f,%d,%.4f,%.0f,%.0f,%.0f,%.0f,%.0f,%.2f,%.0f,%.0f,%.0f,%.4f,%.4f\n",
                    in.year(), in.dataVintage(), in.gdpNominal(), in.population(),
                    in.aiPenetration(), in.topAiFortuneStock(),
                    p.getAiOutputValue(), p.getHumanLaborCostEquivalent(), p.getAiOperatingCost(),
                    p.getNetProductivityGain(), p.getHumanToAiCostRatio(),
                    r.cumulativeNetGainSince2020(),
                    r.revenueModerateCapture().total(), r.revenueStrongCapture().total(),
                    r.aiOutputYoYGrowth(), r.netGainYoYGrowth()));
        }
        Files.writeString(path, sb.toString());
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
