package com.aiubi.report;

import com.aiubi.data.USBaseline2024;
import com.aiubi.historical.HistoricalBackcastEngine;
import com.aiubi.historical.HistoricalYearResult;
import com.aiubi.model.AIProductivityMetrics;
import com.aiubi.model.MacroState;
import com.aiubi.simulation.Scenario;
import com.aiubi.simulation.ScenarioLoader;
import com.aiubi.simulation.SimulationEngine;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;

/**
 * Generates the data-driven narrative brief: AI value vs humans, cost asymmetry,
 * and the case for equal UBI reallocation.
 */
public class CaseForUbiReporter {

    public void write(Path outputPath) throws IOException {
        List<HistoricalYearResult> historical = new HistoricalBackcastEngine().run();
        Scenario freedomDividend = new ScenarioLoader().load(Paths.get("scenarios/freedom-dividend.json"));
        List<MacroState> forward = new SimulationEngine(freedomDividend).run();

        Files.createDirectories(outputPath.getParent());
        Files.writeString(outputPath, buildReport(historical, forward));
    }

    private String buildReport(List<HistoricalYearResult> historical, List<MacroState> forward) {
        HistoricalYearResult y2020 = historical.get(0);
        HistoricalYearResult y2024 = historical.stream()
                .filter(r -> r.inputs().year() == 2024).findFirst().orElse(historical.get(4));
        HistoricalYearResult y2026 = historical.get(historical.size() - 1);

        MacroState fd2025 = findYear(forward, 2025);
        MacroState fd2053 = forward.get(forward.size() - 1);
        AIProductivityMetrics p2025 = fd2025.getProductivityMetrics();
        AIProductivityMetrics p2053 = fd2053.getProductivityMetrics();

        double ubi1kCost = USBaseline2024.annualCostForMonthlyUbi(1_000);
        double ubi2kCost = USBaseline2024.annualCostForMonthlyUbi(2_000);
        double pctGainToUbi1k = p2025.getNetProductivityGain() / ubi1kCost * 100;
        double perCapitaShare2024 = y2024.productivity().getNetProductivityGain() / y2024.inputs().population();

        StringBuilder sb = new StringBuilder();
        sb.append("# The Case for AI-Funded Universal Basic Income\n\n");
        sb.append("*Auto-generated evidence brief from the simulator. ");
        sb.append("Full argument: [docs/the-case-for-ai-ubi.md](../docs/the-case-for-ai-ubi.md)*\n\n");

        sb.append("## Thesis\n\n");
        sb.append("AI is not merely adding to GDP — it is producing economic output at a **fraction of the cost ");
        sb.append("of human labor**. That gap is already measured in trillions of dollars annually. ");
        sb.append("Equal UBI is the institutional mechanism to return that surplus to **everyone**, ");
        sb.append("not only the owners of AI capital.\n\n");

        sb.append("---\n\n");
        sb.append("## Pillar 1: The sheer value AI creates\n\n");
        sb.append("AI-mediated output is a distinct and fast-growing slice of the US economy.\n\n");

        sb.append("| Period | AI Output Value | Net Gain (Human − AI) | Source |\n");
        sb.append("|--------|-----------------|----------------------|--------|\n");
        sb.append(String.format(Locale.US,
                "| 2020 (actual) | %s | %s | Historical backcast |\n",
                fmt(y2020.productivity().getAiOutputValue()),
                fmt(y2020.productivity().getNetProductivityGain())));
        sb.append(String.format(Locale.US,
                "| 2024 (actual) | %s | %s | BEA GDP + McKinsey/Stanford penetration |\n",
                fmt(y2024.productivity().getAiOutputValue()),
                fmt(y2024.productivity().getNetProductivityGain())));
        sb.append(String.format(Locale.US,
                "| 2026 (projection) | %s | %s | CBO GDP extrapolation |\n",
                fmt(y2026.productivity().getAiOutputValue()),
                fmt(y2026.productivity().getNetProductivityGain())));
        sb.append(String.format(Locale.US,
                "| 2053 (Freedom Dividend scenario) | %s | %s | Forward simulator |\n\n",
                fmt(p2053.getAiOutputValue()),
                fmt(p2053.getNetProductivityGain())));

        double growthPct = (y2026.productivity().getAiOutputValue()
                / y2020.productivity().getAiOutputValue() - 1) * 100;
        sb.append(String.format(Locale.US,
                "**2020→2026:** AI output grew **%.0f%%**; cumulative net productivity gain since 2020: **%s**.\n\n",
                growthPct, fmt(y2026.cumulativeNetGainSince2020())));

        sb.append("This is not hypothetical capability — it is calibrated to observed GDP, corporate AI adoption ");
        sb.append("(Stanford HAI, McKinsey), and the 2023–2024 generative-AI inflection. ");
        sb.append("See [`historical/2020-2026-trends.md`](historical/2020-2026-trends.md).\n\n");

        sb.append("---\n\n");
        sb.append("## Pillar 2: AI output vs. human cost — the asymmetry\n\n");
        sb.append("The economic case rests on a simple comparison: **what would it cost humans to do the work AI already does?**\n\n");
        sb.append("```\n");
        sb.append("Human Labor Cost  = loaded wages + benefits for equivalent output\n");
        sb.append("AI Operating Cost ≈ 7% of AI output value (compute, inference, maintenance)\n");
        sb.append("Net Gain          = Human Cost − AI Cost  →  the UBI pool\n");
        sb.append("```\n\n");

        sb.append("| Year | AI Output | Human Cost | AI Cost | **Net Gain** | Human/AI Ratio |\n");
        sb.append("|------|-----------|------------|---------|------------|----------------|\n");
        appendProductivityRow(sb, 2024, y2024.productivity());
        appendProductivityRow(sb, 2025, p2025);
        appendProductivityRow(sb, 2053, p2053);

        sb.append(String.format(Locale.US,
                "\nIn 2025, humans would cost **%s** to produce what AI delivers for **%s** — a **%.1fx** advantage. ",
                fmt(p2025.getHumanLaborCostEquivalent()),
                fmt(p2025.getAiOperatingCost()),
                p2025.getHumanToAiCostRatio()));
        sb.append(String.format(Locale.US,
                "The **net gain alone (%s/yr) covers %.0f%% of a $1,000/month UBI** (%s/yr) ",
                fmt(p2025.getNetProductivityGain()), pctGainToUbi1k, fmt(ubi1kCost)));
        sb.append("before counting wealth taxes on concentrated AI fortunes.\n\n");

        sb.append("By 2053 in the Freedom Dividend scenario, net gain reaches **");
        sb.append(fmt(p2053.getNetProductivityGain()));
        sb.append("**/yr — roughly **");
        sb.append(String.format(Locale.US, "%.0fx", p2053.getNetProductivityGain() / ubi2kCost));
        sb.append("** a $2,000/month UBI program.\n\n");

        sb.append("---\n\n");
        sb.append("## Pillar 3: Reallocate as equal UBI for everyone\n\n");
        sb.append("The surplus exists. The question is **who receives it**.\n\n");

        sb.append("### Why equal and universal?\n\n");
        sb.append("1. **Provenance** — AI productivity draws on decades of public investment (internet, semiconductors, ");
        sb.append("research universities, open data) and collective labor that trained the models. ");
        sb.append("The gains are not solely attributable to a handful of shareholders.\n");
        sb.append("2. **Displacement** — As AI substitutes for human tasks, workers bear the adjustment cost. ");
        sb.append("Equal UBI is severance pay for the whole society, not charity for a subset.\n");
        sb.append("3. **Demand stability** — UBI converts captured surplus into broad consumption, ");
        sb.append("offsetting demand shortfalls from automation (multiplier effect in the simulator).\n");
        sb.append("4. **Scale is modest relative to surplus** — $1,000/month for ~335M people costs **");
        sb.append(fmt(ubi1kCost));
        sb.append("**/yr. In 2024 alone, net AI-vs-human gain was **");
        sb.append(fmt(y2024.productivity().getNetProductivityGain()));
        sb.append("** — **");
        sb.append(fmt(perCapitaShare2024));
        sb.append(" per person** if fully redistributed.\n\n");

        sb.append("### Concentration vs. redistribution\n\n");
        sb.append("| | Concentration Failure | Freedom Dividend |\n");
        sb.append("|---|----------------------|------------------|\n");
        sb.append("| UBI | $1,000/mo | $1,000/mo |\n");
        sb.append("| Capture rate | ~10% (status quo) | ~78% (strong policy) |\n");
        sb.append("| 2053 net productivity gain | ~$38T/yr | ~$28T/yr |\n");
        sb.append("| 2053 capturable revenue | ~$3.8T/yr | ~$40T/yr |\n");
        sb.append("| Sustainable? | **No** — $118T cumulative gap | **Yes** — surplus from 2026 |\n\n");

        sb.append("Same underlying AI productivity. **Policy capture**, not technology, determines whether ");
        sb.append("everyone receives a dividend or fortunes compound privately.\n\n");

        sb.append("### The trillionaire proof\n\n");
        sb.append(String.format(Locale.US,
                "Top AI-linked US fortunes: **%s** (2024 actual) → **%s** (2026 projection). ",
                fmt(y2024.inputs().topAiFortuneStock()),
                fmt(y2026.inputs().topAiFortuneStock())));
        sb.append(String.format(Locale.US,
                "A $1,000/month UBI costs **%s/yr** — less than **2×** the 2024 fortune cohort alone. ",
                fmt(ubi1kCost)));
        sb.append("If individual fortunes can reach trillionaire scale, funding universal floor income ");
        sb.append("is an **allocation problem**, not a feasibility problem.\n\n");

        sb.append("---\n\n");
        sb.append("### How the gap closes\n\n");
        sb.append("The productivity pool alone covers ~40% of $1k/mo UBI in 2024. ");
        sb.append("Full funding requires **wealth and output taxes**, not savings alone:\n\n");
        sb.append("- **AI GDP dividend** — levy on AI-attributed output\n");
        sb.append("- **Fortune stock tax** — annual levy on concentrated AI wealth\n");
        sb.append("- **Wealth windfall tax** — capture appreciation in AI-linked assets\n");
        sb.append("- **Displacement levy** — link automation to social insurance\n");
        sb.append("- **Sovereign AI fund** — public equity stake (Alaska Permanent Fund model)\n\n");

        sb.append(String.format(Locale.US,
                "Under **counterfactual** strong-capture policy, historical backcast shows revenue of **%s** ",
                fmt(y2024.revenueStrongCapture().total())));
        sb.append(String.format(Locale.US,
                "vs. UBI cost **%s** in 2024 — but this assumes 78%% capture, not observed receipts. ",
                fmt(ubi1kCost)));
        sb.append("Forward simulation: sustainable from **2026** under Freedom Dividend tax stack.\n\n");

        sb.append("---\n\n");
        sb.append("## Bottom line\n\n");
        sb.append("| Claim | Evidence |\n");
        sb.append("|-------|----------|\n");
        sb.append("| AI creates enormous value | $3.4T+ AI output by 2026 (projection) |\n");
        sb.append("| AI is far cheaper than humans | 10–13× human/AI cost ratio, 2020–2053 |\n");
        sb.append("| A massive UBI pool exists | $4.6T cumulative actual (2020–2024) |\n");
        sb.append("| Full $1k UBI needs policy | Pool covers ~40%; wealth taxes close gap |\n");
        sb.append("| Capture is the binding constraint | 10% capture fails; 78% succeeds |\n\n");

        sb.append("**The technology has already created the surplus. UBI is how everyone shares it.**\n\n");

        sb.append("---\n\n");
        sb.append("## Further reading\n\n");
        sb.append("- [The Case for AI UBI (full essay)](../docs/the-case-for-ai-ubi.md)\n");
        sb.append("- [Historical methodology](../docs/historical-methodology.md)\n");
        sb.append("- [Productivity summary](productivity-summary.md)\n");
        sb.append("- [Revenue summary](revenue-summary.md)\n");

        return sb.toString();
    }

    private static void appendProductivityRow(StringBuilder sb, int year, AIProductivityMetrics p) {
        sb.append(String.format(Locale.US,
                "| %d | %s | %s | %s | **%s** | %.1fx |\n",
                year,
                fmt(p.getAiOutputValue()),
                fmt(p.getHumanLaborCostEquivalent()),
                fmt(p.getAiOperatingCost()),
                fmt(p.getNetProductivityGain()),
                p.getHumanToAiCostRatio()));
    }

    private static MacroState findYear(List<MacroState> history, int year) {
        return history.stream()
                .filter(s -> s.getYear() == year)
                .findFirst()
                .orElse(history.get(0));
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
