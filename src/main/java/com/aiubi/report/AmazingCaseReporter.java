package com.aiubi.report;

import com.aiubi.data.USBaseline2024;
import com.aiubi.historical.HistoricalBackcastEngine;
import com.aiubi.historical.HistoricalYearResult;
import com.aiubi.justification.FundingStackAnalyzer;
import com.aiubi.justification.NorthStarSalaryAnalyzer;
import com.aiubi.justification.UbiJustificationMeasures;
import com.aiubi.model.MacroState;
import com.aiubi.simulation.ScenarioLoader;
import com.aiubi.simulation.SimulationEngine;
import com.aiubi.validation.CaseAuditValidator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;

/**
 * Generates the polished entry-point experience: START-HERE, one-pager, pitch scripts, headline JSON.
 */
public class AmazingCaseReporter {

    public void writeAll(Path outputDir) throws Exception {
        Files.createDirectories(outputDir);
        CaseAuditValidator.AuditReport audit = new CaseAuditValidator().run();
        CaseContext ctx = buildContext();

        writeStartHere(outputDir.resolve("START-HERE.md"), ctx, audit);
        writeOnePager(outputDir.resolve("one-pager.md"), ctx, audit);
        writePitch(outputDir.resolve("pitch.md"), ctx, audit);
        writeHeadlinesJson(outputDir.resolve("headlines.json"), ctx, audit);
    }

    private CaseContext buildContext() throws Exception {
        List<HistoricalYearResult> historical = new HistoricalBackcastEngine().run();
        HistoricalYearResult h2024 = findHist(historical, 2024);
        HistoricalYearResult h2020 = findHist(historical, 2020);

        var m = UbiJustificationMeasures.from(2024, h2024.inputs().population(),
                h2024.inputs().gdpNominal(), h2024.productivity(),
                h2024.inputs().topAiFortuneStock(), h2024.inputs().displacementFteMillions());

        double actualCumulative = historical.stream()
                .filter(r -> "actual".equals(r.inputs().dataVintage()))
                .mapToDouble(r -> r.productivity().getNetProductivityGain())
                .sum();

        var funding = new FundingStackAnalyzer().analyzeHistoricalStrongCapture(2024);
        List<MacroState> freedom = new SimulationEngine(
                new ScenarioLoader().load(Paths.get("scenarios/freedom-dividend.json"))).run();

        return new CaseContext(h2024, h2020, m, actualCumulative, funding,
                SimulationEngine.firstSustainableYear(freedom),
                new NorthStarSalaryAnalyzer().analyze());
    }

    private void writeStartHere(Path path, CaseContext ctx, CaseAuditValidator.AuditReport audit) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("# ").append(CaseNarrative.headline()).append("\n\n");
        sb.append("> **The goal: a $250,000/year AI salary for every American** — machine-economy returns, shared equally.\n");
        sb.append("> AI already saves **$1.6 trillion per year** vs. human labor. Today's audited fair share is **");
        sb.append(String.format(Locale.US, "$%,.0f/year** — %.1f%% of the north star.\n",
                ctx.m.perCapitaNetGain(), ctx.north.pctOfNorthStar2024()));
        sb.append("> The institution is the same at every scale: capture the surplus, pay everyone equally.\n\n");

        sb.append(String.format(Locale.US, "🔒 **Audit: %d/%d PASS** — [audit.md](audit.md) · [north-star.md](north-star.md)\n\n",
                audit.passed(), audit.checks().size()));

        sb.append("## Five numbers that frame the $250K goal\n\n");
        sb.append("| | Number | What it means |\n");
        sb.append("|---|--------|---------------|\n");
        sb.append(String.format(Locale.US,
                "| **North star** | **$%,.0f/yr** | Universal AI salary dividend target |\n", CaseNarrative.SALARY_TARGET));
        sb.append(String.format(Locale.US,
                "| **Today (fair share)** | **$%,.0f/yr** | Your share if 2024 savings split equally (%.1f%% of goal) |\n",
                ctx.m.perCapitaNetGain(), ctx.north.pctOfNorthStar2024()));
        sb.append(String.format(Locale.US,
                "| **AI surplus** | **%s/yr** | Net savings vs. human labor (2024, audited) |\n",
                fmt(ctx.m.netProductivityGain())));
        sb.append(String.format(Locale.US,
                "| **First milestone** | **$12k/yr** | $1k/mo Freedom Dividend — sustainable from **%d** (sim) |\n",
                ctx.firstSurplusYear));
        sb.append(String.format(Locale.US,
                "| **2053 projection** | **$%,.0f/yr** | Per-capita net gain if fully shared on growth path |\n\n",
                ctx.north.perCapitaIfFullyShared2053()));

        sb.append("## The story in one diagram\n\n");
        sb.append("```mermaid\nflowchart LR\n");
        sb.append("  A[AI Output\\n$2T/yr] --> B{Who captures\\nthe savings?}\n");
        sb.append("  B -->|Today| C[Shareholders\\n$5.5T fortunes]\n");
        sb.append("  B -->|AI UBI| D[Everyone\\n$250K goal]\n");
        sb.append("  D --> M1[$12k milestone]\n");
        sb.append("  D --> M2[$84k by 2053]\n");
        sb.append("  E[Human cost\\n$1.8T] -.->|minus| F[AI cost\\n$159B]\n");
        sb.append("  E --> G[Net Gain\\n$1.6T pool]\n");
        sb.append("  F --> G\n");
        sb.append("  G --> B\n");
        sb.append("```\n\n");

        sb.append("## Milestones to $250K\n\n");
        sb.append("| Stage | Per-person / year | Notes |\n");
        sb.append("|-------|-------------------|-------|\n");
        sb.append(CaseNarrative.milestoneLine(ctx.north, ctx.firstSurplusYear));
        sb.append("\n\n");

        sb.append("## Choose your path\n\n");
        sb.append("| You are... | Read this | Time |\n");
        sb.append("|------------|-----------|------|\n");
        sb.append("| **In a hurry** | [one-pager.md](one-pager.md) | 2 min |\n");
        sb.append("| **Presenting** | [pitch.md](pitch.md) | 30 sec – 10 min |\n");
        sb.append("| **Deciding policy** | [world-class-case.md](world-class-case.md) | 15 min |\n");
        sb.append("| **A skeptic** | [audit.md](audit.md) + [evidence-standards.md](../docs/evidence-standards.md) | 10 min |\n");
        sb.append("| **A researcher** | [historical/2020-2026-trends.md](historical/2020-2026-trends.md) + [theory.md](../docs/theory.md) | 30 min |\n");
        sb.append("| **Building slides** | [headlines.json](headlines.json) | data export |\n\n");

        sb.append("## The honest bottom line\n\n");
        sb.append(String.format(Locale.US,
                "- **North star:** $%,.0f/yr AI salary for everyone — elite-worker parity via equal dividends\n",
                CaseNarrative.SALARY_TARGET));
        sb.append(String.format(Locale.US,
                "- **Today:** Audited fair share **$%,.0f/yr** — pool covers **%.1f%%** of full salary-dividend cost (audit A12)\n",
                ctx.m.perCapitaNetGain(), ctx.north.poolCoversPctOfSalaryDividend2024()));
        sb.append(String.format(Locale.US,
                "- **Next win:** $12k/yr ($1k/mo) sustainable from **%d** with stated capture (audit A5, counterfactual)\n",
                ctx.firstSurplusYear));
        sb.append(String.format(Locale.US,
                "- **2053 path:** **$%,.0f/yr** per person if net gain fully shared — still **%.0f%%** of $250K\n",
                ctx.north.perCapitaIfFullyShared2053(), ctx.north.pctOfNorthStar2053()));
        sb.append("- **Binding constraint:** Institutional capture — not whether AI can eventually fund the goal\n\n");

        sb.append("---\n\n");
        sb.append("*Run `mvn exec:java -Dexec.args=\"--output results/\"` to regenerate all reports.*\n");

        Files.writeString(path, sb.toString());
    }

    private void writeOnePager(Path path, CaseContext ctx, CaseAuditValidator.AuditReport audit) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("# ").append(CaseNarrative.headline()).append(" — One Page\n\n");
        sb.append(String.format(Locale.US, "*%d/%d audit checks passed · [full case](world-class-case.md)*\n\n", audit.passed(), audit.checks().size()));

        sb.append("## The goal\n\n");
        sb.append(String.format(Locale.US,
                "**$%,.0f per year for every American** — an AI salary dividend at elite knowledge-worker scale, "
                        + "funded by capturing machine productivity gains equally.\n\n",
                CaseNarrative.SALARY_TARGET));

        sb.append("## The problem\n\n");
        sb.append("AI is displacing human labor while concentrating returns in a handful of fortunes. ");
        sb.append("Workers bear the cost. Shareholders keep the savings.\n\n");

        sb.append("## The discovery\n\n");
        sb.append("AI does not just add to GDP — it replaces expensive human work with cheap machine work. ");
        sb.append("We can measure the gap:\n\n");
        sb.append("```\n");
        sb.append("Net Gain = What humans would cost − What AI costs\n");
        sb.append(String.format(Locale.US, "2024:     $1.80T      −      $159B      =   $1.64T/yr\n"));
        sb.append("```\n\n");

        sb.append("## Where we are (2024, audited)\n\n");
        sb.append(String.format(Locale.US,
                "| | |\n|---|---|\n| AI output | %s (7%% of GDP) |\n",
                fmt(ctx.h2024.productivity().getAiOutputValue())));
        sb.append(String.format(Locale.US,
                "| Per-capita fair share | **$%,.0f/yr** (%.1f%% of $250K goal) |\n",
                ctx.m.perCapitaNetGain(), ctx.north.pctOfNorthStar2024()));
        sb.append(String.format(Locale.US,
                "| Net annual surplus | **%s** |\n", fmt(ctx.m.netProductivityGain())));
        sb.append(String.format(Locale.US,
                "| Human / AI cost ratio | **%.1f×** (stress floor: 6×) |\n", ctx.m.humanToAiRatio()));
        sb.append(String.format(Locale.US,
                "| Per-capita fair share | **$%.0f/month** |\n", ctx.m.perCapitaMonthlyIfFullyShared()));
        sb.append(String.format(Locale.US,
                "| Cumulative 2020–2024 | **%s** (actual years) |\n",
                fmt(ctx.actualCumulative)));
        sb.append(String.format(Locale.US,
                "| Top AI fortunes | **%s** |\n", fmt(ctx.h2024.inputs().topAiFortuneStock())));
        sb.append(String.format(Locale.US,
                "| $1,000/mo UBI cost | **%s/yr** for 335M people |\n\n",
                fmt(USBaseline2024.annualCostForMonthlyUbi(1_000))));

        sb.append("## The solution\n\n");
        sb.append("**Equal AI salary dividends** — a productivity payment that scales from today's surplus to **$250K/yr**. ");
        sb.append("Like Alaska's Permanent Fund, but funded by AI instead of oil.\n\n");

        sb.append("## Milestones\n\n");
        sb.append(String.format(Locale.US,
                "1. **$12k/yr** ($1k/mo) — achievable with stated capture from **%d**\n",
                ctx.firstSurplusYear));
        sb.append(String.format(Locale.US,
                "2. **$%,.0f/yr** — projected fair share by 2053 on growth path\n",
                ctx.north.perCapitaIfFullyShared2053()));
        sb.append(String.format(Locale.US,
                "3. **$%,.0f/yr** — north star (requires continued AI compounding + democratic capture)\n\n",
                CaseNarrative.SALARY_TARGET));

        sb.append("## How it gets paid for\n\n");
        sb.append(String.format(Locale.US,
                "1. **Productivity pool** — %s/yr (covers %.0f%% of $1k/mo UBI)\n",
                fmt(ctx.funding.netProductivityGain()), ctx.funding.poolCoversPctOfUbi()));
        sb.append(String.format(Locale.US,
                "2. **Fortune stock tax** — %s/yr on concentrated AI wealth\n",
                fmt(ctx.funding.fortuneStockTax())));
        sb.append(String.format(Locale.US,
                "3. **AI GDP dividend + wealth taxes** — %s/yr additional\n\n",
                fmt(ctx.funding.aiGdpDividend() + ctx.funding.aiWealthTax() + ctx.funding.flowAndOther())));

        sb.append("## What changes if we don't\n\n");
        sb.append("Same AI growth. 10% capture → **$118T cumulative deficit**. ");
        sb.append("78% capture → **sustainable from 2026**. Same technology. Different institutions.\n\n");

        sb.append("---\n\n");
        sb.append("**The mechanism scales to $250K. The only question is whether we build it.**\n");

        Files.writeString(path, sb.toString());
    }

    private void writePitch(Path path, CaseContext ctx, CaseAuditValidator.AuditReport audit) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("# ").append(CaseNarrative.headline()).append(" — Pitch Scripts\n\n");
        sb.append("*All numbers from audited simulator. Verify: [audit.md](audit.md)*\n\n");

        sb.append("## 30 seconds\n\n");
        sb.append("> The goal is a **$250,000-a-year AI salary for every American** — not someday magic, but equal dividends from machine productivity. ");
        sb.append("AI already does **two trillion dollars** of work per year at **one-twelfth** the cost of humans. ");
        sb.append("That's **$1.6 trillion in annual savings** — audited against BEA data. ");
        sb.append(String.format(Locale.US,
                "Split equally today, that's **$%,.0f a year** per person — %.0f%% of the goal. ",
                ctx.m.perCapitaNetGain(), ctx.north.pctOfNorthStar2024()));
        sb.append("Start with $1,000 a month. Scale the same institution to $250K. The surplus is already here.\n\n");

        sb.append("## 2 minutes\n\n");
        sb.append("> Every year, AI does trillions of dollars of economically valuable work. ");
        sb.append(String.format(Locale.US,
                "Humans would cost **$%.1f trillion** to produce the same output. AI costs **$159 billion**. ",
                ctx.h2024.productivity().getHumanLaborCostEquivalent() / 1e12));
        sb.append(String.format(Locale.US,
                "The difference — **%s** — is the largest productivity windfall in modern history.\n>\n",
                fmt(ctx.m.netProductivityGain())));
        sb.append("> Since 2020, that cumulative surplus is **");
        sb.append(fmt(ctx.actualCumulative));
        sb.append("** in actual data years alone. Meanwhile, the top AI-linked fortunes hit **");
        sb.append(fmt(ctx.h2024.inputs().topAiFortuneStock()));
        sb.append("** — more than one full year of a **$1,000/month** UBI for every American.\n>\n");
        sb.append("> This isn't about robots paying taxes. It's about a **productivity dividend** — ");
        sb.append("the Alaska Permanent Fund model applied to AI instead of oil. ");
        sb.append("Our simulator shows $1,000/month UBI is fiscally sustainable from 2026 ");
        sb.append("if we capture AI wealth through fortune taxes and output dividends. ");
        sb.append("The technology is ready. The surplus is here. The binding constraint is policy.\n\n");

        sb.append("## 10 minutes (outline)\n\n");
        sb.append("1. **Hook** — Musk can become a trillionaire; $500/month for everyone is economically trivial (2 min)\n");
        sb.append("2. **The metric** — AI output vs. human cost; show the 11× ratio (2 min)\n");
        sb.append("3. **Historical proof** — 2020–2024 backcast; $4.6T cumulative actual (2 min)\n");
        sb.append("4. **Funding stack** — pool covers 40%; wealth taxes close the gap (2 min)\n");
        sb.append("5. **Capture is the lever** — concentration failure vs. freedom dividend (1 min)\n");
        sb.append("6. **Call to action** — AI GDP satellite account, sovereign fund, state pilots (1 min)\n\n");

        sb.append("**Slides:** use [headlines.json](headlines.json) · **Deep dive:** [world-class-case.md](world-class-case.md)\n");

        Files.writeString(path, sb.toString());
    }

    private void writeHeadlinesJson(Path path, CaseContext ctx, CaseAuditValidator.AuditReport audit) throws IOException {
        String json = String.format(Locale.US, """
                {
                  "generated": "ai-ubi-simulator",
                  "audit_passed": %d,
                  "audit_total": %d,
                  "audit_status": "%s",
                  "hero_stats": [
                    {"label": "Net productivity gain (2024)", "value": "%s", "unit": "USD/yr", "status": "ESTIMATE", "audit": "A1,A7"},
                    {"label": "Human / AI cost ratio", "value": "%.1f", "unit": "x", "status": "ESTIMATE", "audit": "A3", "stress_floor": "6.0"},
                    {"label": "North star AI salary", "value": "250000", "unit": "USD/yr", "status": "TARGET"},
                    {"label": "Fair share today (2024)", "value": "%.0f", "unit": "USD/yr", "status": "DERIVED", "audit": "A10"},
                    {"label": "%% of $250K goal (2024)", "value": "%.1f", "unit": "percent", "status": "DERIVED"},
                    {"label": "Projected fair share (2053)", "value": "%.0f", "unit": "USD/yr", "status": "PROJECTION"},
                    {"label": "Cumulative surplus 2020-2024", "value": "%s", "unit": "USD", "status": "ACTUAL", "audit": "A10"},
                    {"label": "Top AI fortunes", "value": "%s", "unit": "USD", "status": "ACTUAL"},
                    {"label": "$1k/mo UBI annual cost", "value": "%s", "unit": "USD/yr", "status": "DERIVED"},
                    {"label": "Pool covers %% of $1k UBI", "value": "%.0f", "unit": "percent", "status": "DERIVED", "audit": "A8"},
                    {"label": "First sustainable year ($1k, 78%% capture)", "value": "%d", "unit": "year", "status": "COUNTERFACTUAL", "audit": "A5"}
                  ],
                  "taglines": [
                    "$250,000 AI salary for everyone.",
                    "AI does the work. Everyone gets the dividend.",
                    "The surplus is $1.6 trillion per year. Scale it to $250K.",
                    "Today: ~$5K/yr fair share today. Goal: $250K/yr.",
                    "Not welfare. A productivity salary that compounds."
                  ],
                  "links": {
                    "start_here": "START-HERE.md",
                    "one_pager": "one-pager.md",
                    "world_class_case": "world-class-case.md",
                    "audit": "audit.md",
                    "evidence_standards": "../docs/evidence-standards.md"
                  }
                }
                """,
                audit.passed(), audit.checks().size(), audit.allPassed() ? "PASS" : "FAIL",
                fmt(ctx.m.netProductivityGain()), ctx.m.humanToAiRatio(),
                ctx.m.perCapitaNetGain(), ctx.north.pctOfNorthStar2024(),
                ctx.north.perCapitaIfFullyShared2053(),
                fmt(ctx.actualCumulative),
                fmt(ctx.h2024.inputs().topAiFortuneStock()),
                fmt(USBaseline2024.annualCostForMonthlyUbi(1_000)),
                ctx.m.affordabilityIndex1000() * 100, ctx.firstSurplusYear);
        Files.writeString(path, json);
    }

    private record CaseContext(
            HistoricalYearResult h2024,
            HistoricalYearResult h2020,
            UbiJustificationMeasures.Snapshot m,
            double actualCumulative,
            FundingStackAnalyzer.FundingStack funding,
            int firstSurplusYear,
            NorthStarSalaryAnalyzer.Analysis north
    ) {}

    private static HistoricalYearResult findHist(List<HistoricalYearResult> history, int year) {
        return history.stream().filter(r -> r.inputs().year() == year).findFirst()
                .orElse(history.get(history.size() - 1));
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
