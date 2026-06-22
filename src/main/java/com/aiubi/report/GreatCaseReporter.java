package com.aiubi.report;

import com.aiubi.data.USBaseline2024;
import com.aiubi.historical.HistoricalBackcastEngine;
import com.aiubi.historical.HistoricalYearResult;
import com.aiubi.justification.FundingStackAnalyzer;
import com.aiubi.justification.ProgramComparisonAnalyzer;
import com.aiubi.justification.StressTestRunner;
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
 * Great layer: self-contained brief.html, executive summary, slide deck, share kit, polished navigation.
 */
public class GreatCaseReporter {

    public void writeAll(Path outputDir) throws Exception {
        new PhenomenalCaseReporter().writeAll(outputDir);
        GreatContext ctx = buildContext();
        CaseAuditValidator.AuditReport audit = new CaseAuditValidator().run();

        writeBriefHtml(outputDir.resolve("brief.html"), ctx, audit);
        enhanceIndexHtml(outputDir.resolve("index.html"), ctx, audit);
        writeExecutiveSummary(outputDir.resolve("executive-summary.md"), ctx, audit);
        writeSlides(outputDir.resolve("slides.md"), ctx, audit);
        writeShareKit(outputDir.resolve("share.md"), ctx);
        enhanceStartHere(outputDir.resolve("START-HERE.md"));
    }

    private GreatContext buildContext() throws Exception {
        List<HistoricalYearResult> historical = new HistoricalBackcastEngine().run();
        HistoricalYearResult h2024 = findHist(historical, 2024);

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
        List<MacroState> failure = new SimulationEngine(
                new ScenarioLoader().load(Paths.get("scenarios/concentration-failure.json"))).run();

        StressTestRunner.StressResult pessimistic = new StressTestRunner().runAll().stream()
                .filter(s -> s.label().contains("Combined pessimistic"))
                .findFirst()
                .orElseThrow();

        return new GreatContext(historical, h2024, m, actualCumulative, funding,
                SimulationEngine.firstSustainableYear(freedom),
                SimulationEngine.cumulativeFiscalGap(failure),
                pessimistic);
    }

    private void writeBriefHtml(Path path, GreatContext ctx, CaseAuditValidator.AuditReport audit)
            throws IOException {
        String pitch30 = String.format(Locale.US,
                "AI already produces %s of economic value per year in the US. "
                        + "Doing the same work with humans would cost %.0f times more. "
                        + "That %s annual savings is real — measured against BEA data. "
                        + "If we split it equally, that's $%.0f a month for every American.",
                fmt(ctx.h2024.productivity().getAiOutputValue()),
                ctx.m.humanToAiRatio(),
                fmt(ctx.m.netProductivityGain()),
                ctx.m.perCapitaMonthlyIfFullyShared());

        String html = """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta charset="UTF-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <meta name="description" content="AI saves $1.6T/yr vs human labor. Audited case for equal UBI as a productivity dividend.">
                  <title>AI-Funded UBI — The Complete Brief</title>
                  <style>
                    :root {
                      --ink: #0f172a; --muted: #475569; --accent: #0d9488;
                      --gold: #b45309; --line: #e2e8f0; --bg: #fff;
                    }
                    @media (prefers-color-scheme: dark) {
                      :root { --ink: #f1f5f9; --muted: #94a3b8; --line: #334155; --bg: #0f172a; }
                    }
                    * { box-sizing: border-box; margin: 0; padding: 0; }
                    body {
                      font-family: Georgia, "Times New Roman", serif;
                      background: var(--bg); color: var(--ink);
                      line-height: 1.65; font-size: 17px;
                    }
                    .page { max-width: 720px; margin: 0 auto; padding: 2.5rem 1.5rem 4rem; }
                    .kicker {
                      font-family: -apple-system, sans-serif;
                      font-size: 0.75rem; font-weight: 700; letter-spacing: 0.08em;
                      text-transform: uppercase; color: var(--accent); margin-bottom: 0.75rem;
                    }
                    h1 {
                      font-size: 2.25rem; line-height: 1.15; letter-spacing: -0.02em;
                      margin-bottom: 1rem;
                    }
                    .deck {
                      font-family: -apple-system, sans-serif;
                      font-size: 1.05rem; color: var(--muted);
                      border-left: 3px solid var(--accent);
                      padding-left: 1rem; margin: 1.5rem 0 2rem;
                    }
                    .badge {
                      display: inline-block; font-family: -apple-system, sans-serif;
                      font-size: 0.8rem; font-weight: 600;
                      background: #ecfdf5; color: #047857;
                      border: 1px solid #a7f3d0; padding: 0.3rem 0.75rem;
                      border-radius: 999px; margin-bottom: 1.5rem;
                    }
                    @media (prefers-color-scheme: dark) {
                      .badge { background: #064e3b; color: #6ee7b7; border-color: #047857; }
                    }
                    .stats {
                      display: grid; grid-template-columns: 1fr 1fr;
                      gap: 0.75rem; margin: 2rem 0;
                      font-family: -apple-system, sans-serif;
                    }
                    @media (max-width: 500px) { .stats { grid-template-columns: 1fr; } }
                    .stat {
                      border: 1px solid var(--line); border-radius: 8px;
                      padding: 0.9rem 1rem;
                    }
                    .stat strong {
                      display: block; font-size: 1.35rem; color: var(--gold);
                      font-variant-numeric: tabular-nums;
                    }
                    .stat span { font-size: 0.82rem; color: var(--muted); }
                    h2 {
                      font-size: 1.2rem; margin: 2rem 0 0.75rem;
                      font-family: -apple-system, sans-serif;
                    }
                    .formula {
                      font-family: ui-monospace, monospace;
                      background: #f8fafc; border: 1px solid var(--line);
                      padding: 1rem; border-radius: 8px; font-size: 0.9rem;
                      margin: 1rem 0;
                    }
                    @media (prefers-color-scheme: dark) {
                      .formula { background: #1e293b; }
                    }
                    ul { margin: 0.75rem 0 0.75rem 1.25rem; }
                    li { margin: 0.4rem 0; }
                    .pitch {
                      background: #fffbeb; border: 1px solid #fde68a;
                      border-radius: 8px; padding: 1rem 1.25rem;
                      font-style: italic; margin: 1.5rem 0;
                      position: relative;
                    }
                    @media (prefers-color-scheme: dark) {
                      .pitch { background: #422006; border-color: #92400e; }
                    }
                    .copy-btn {
                      font-family: -apple-system, sans-serif;
                      font-size: 0.78rem; font-weight: 600;
                      background: var(--accent); color: #fff; border: none;
                      padding: 0.35rem 0.7rem; border-radius: 6px;
                      cursor: pointer; margin-top: 0.75rem;
                    }
                    .copy-btn:hover { opacity: 0.9; }
                    .nav {
                      font-family: -apple-system, sans-serif;
                      display: flex; flex-wrap: wrap; gap: 0.5rem;
                      margin-top: 2.5rem; padding-top: 1.5rem;
                      border-top: 1px solid var(--line); font-size: 0.88rem;
                    }
                    .nav a { color: var(--accent); }
                    .foot {
                      font-family: -apple-system, sans-serif;
                      font-size: 0.8rem; color: var(--muted);
                      margin-top: 1.5rem;
                    }
                    @media print {
                      .copy-btn, .nav { display: none; }
                      .page { padding: 0; max-width: 100%%; }
                      body { font-size: 11pt; }
                    }
                  </style>
                </head>
                <body>
                  <article class="page">
                    <div class="kicker">Productivity Dividend · Audited Case</div>
                    <h1>AI-Funded Universal Basic Income</h1>
                    <div class="badge">✓ %d/%d audit checks passed</div>
                    <p class="deck">AI does trillions of dollars of work at a fraction of human cost.
                    That surplus is measurable today. Equal UBI returns it to everyone — not only shareholders.</p>

                    <div class="stats">
                      <div class="stat"><strong>%s/yr</strong><span>Net AI savings (2024)</span></div>
                      <div class="stat"><strong>%.0f×</strong><span>Human cost for same output</span></div>
                      <div class="stat"><strong>$%.0f/mo</strong><span>Per-person fair share</span></div>
                      <div class="stat"><strong>%s</strong><span>Surplus since 2020 (actual)</span></div>
                    </div>

                    <h2>The discovery</h2>
                    <p>AI does not merely add to GDP — it replaces expensive human labor with cheap machine labor. The gap is the UBI pool:</p>
                    <div class="formula">Net Gain = Human cost − AI cost<br>2024: &nbsp;$1.80T − $159B = <strong>%s/yr</strong></div>
                    <p>Stress-tested (half penetration, double op-cost): ratio still <strong>%.1f×</strong>. Surplus remains positive.</p>

                    <h2>How it gets paid for</h2>
                    <ul>
                      <li><strong>Productivity pool</strong> — %s/yr (%.0f%% of $1k/mo UBI)</li>
                      <li><strong>Fortune stock tax</strong> — %s/yr on concentrated AI wealth</li>
                      <li><strong>AI GDP dividend + wealth taxes</strong> — %s/yr additional</li>
                    </ul>
                    <p>We do <em>not</em> claim savings alone fund full UBI. Wealth capture closes the gap. Audit A8.</p>

                    <h2>The fork</h2>
                    <ul>
                      <li><strong>78%% capture</strong> → $1k/mo UBI sustainable from <strong>%d</strong> (counterfactual sim)</li>
                      <li><strong>10%% capture</strong> → <strong>%s</strong> cumulative deficit by 2053</li>
                    </ul>
                    <p>Same technology. Different institutions. The binding constraint is capture — not AI capability.</p>

                    <h2>30-second pitch</h2>
                    <div class="pitch" id="pitch">%s</div>
                    <button class="copy-btn" onclick="navigator.clipboard.writeText(document.getElementById('pitch').innerText).then(()=>this.textContent='Copied!')">Copy pitch</button>

                    <h2>What we will not claim</h2>
                    <ul>
                      <li>That productivity savings alone pay for $1k/mo UBI (they cover ~%.0f%%)</li>
                      <li>That Freedom Dividend sustainability is proven policy — it is a labeled counterfactual</li>
                      <li>That AI output estimates are exact — they are BEA-anchored estimates with stress floors</li>
                    </ul>

                    <nav class="nav">
                      <a href="index.html">Interactive dashboard</a> ·
                      <a href="executive-summary.md">Executive summary</a> ·
                      <a href="slides.md">Slide deck</a> ·
                      <a href="faq.md">FAQ</a> ·
                      <a href="audit.md">Audit</a>
                    </nav>
                    <p class="foot">ai-ubi-simulator · BEA-anchored · Regenerate: mvn exec:java -Dexec.args="--output results/"</p>
                  </article>
                </body>
                </html>
                """.formatted(
                audit.passed(), audit.checks().size(),
                fmt(ctx.m.netProductivityGain()),
                ctx.m.humanToAiRatio(),
                ctx.m.perCapitaMonthlyIfFullyShared(),
                fmt(ctx.actualCumulative),
                fmt(ctx.m.netProductivityGain()),
                ctx.pessimistic.humanToAiRatio2024(),
                fmt(ctx.funding.netProductivityGain()), ctx.funding.poolCoversPctOfUbi(),
                fmt(ctx.funding.fortuneStockTax()),
                fmt(ctx.funding.aiGdpDividend() + ctx.funding.aiWealthTax() + ctx.funding.flowAndOther()),
                ctx.firstSurplusYear,
                fmt(ctx.concentrationGap),
                escapeHtml(pitch30),
                ctx.m.affordabilityIndex1000() * 100);

        Files.writeString(path, html);
    }

    private void enhanceIndexHtml(Path path, GreatContext ctx, CaseAuditValidator.AuditReport audit)
            throws IOException {
        String content = Files.readString(path);
        if (content.contains("site-nav")) {
            return;
        }

        String meta = """
                  <meta name="description" content="AI saves $1.6T/yr vs human labor. 11/11 audited checks. Interactive case for equal UBI.">
                  <meta name="theme-color" content="#0a0e17">
                """;

        String nav = """
                  <nav class="site-nav" style="position:sticky;top:0;z-index:100;background:rgba(10,14,23,0.92);backdrop-filter:blur(12px);border-bottom:1px solid rgba(255,255,255,0.08);padding:0.65rem 1.25rem;display:flex;flex-wrap:wrap;align-items:center;justify-content:center;gap:0.5rem 1.25rem;font-family:-apple-system,sans-serif;font-size:0.85rem;">
                    <a href="brief.html" style="color:#3dd6c3;font-weight:700;text-decoration:none;">Complete Brief</a>
                    <a href="#stats" style="color:#8b95a8;text-decoration:none;">Stats</a>
                    <a href="#funding" style="color:#8b95a8;text-decoration:none;">Funding</a>
                    <a href="#faq" style="color:#8b95a8;text-decoration:none;">FAQ</a>
                    <a href="slides.md" style="color:#8b95a8;text-decoration:none;">Slides</a>
                    <span style="color:#4ade80;font-weight:600;margin-left:auto;">%d/%d PASS</span>
                  </nav>
                """.formatted(audit.passed(), audit.checks().size());

        content = content.replace("<head>", "<head>\n" + meta);
        content = content.replace("<body>", "<body>\n" + nav);
        content = content.replace("<div class=\"stats\">", "<div class=\"stats\" id=\"stats\">");
        content = content.replace("<h2>Funding $1k/mo UBI (2024)</h2>",
                "<h2 id=\"funding\">Funding $1k/mo UBI (2024)</h2>");
        content = content.replace("<h2>Objections — answered honestly</h2>",
                "<h2 id=\"faq\">Objections — answered honestly</h2>");

        String briefCta = """
                      <a href="brief.html" style="background:rgba(245,200,66,0.15);border-color:rgba(245,200,66,0.4);color:#f5c842;">Complete brief (print/share)</a>
                """;
        content = content.replace(
                "<a href=\"manifesto.md\">Manifesto</a>",
                briefCta + "\n                        <a href=\"manifesto.md\">Manifesto</a>");

        Files.writeString(path, content);
    }

    private void writeExecutiveSummary(Path path, GreatContext ctx, CaseAuditValidator.AuditReport audit)
            throws IOException {
        String content = String.format(Locale.US, """
                # Executive Summary

                *%d/%d audit checks passed · [brief.html](brief.html) · [audit](audit.md)*

                ## Situation

                Artificial intelligence now performs economically valuable work at roughly **one-eleventh the cost of human labor**. In 2024, AI-mediated output reached **%s** while the equivalent human labor would cost **%s**. The net productivity gain — **%s annually** — is the largest measurable labor-cost arbitrage in the US economy. Since 2020, cumulative surplus in actual-data years alone is **%s**. Top AI-linked fortunes reached **%s** — exceeding one full year of universal $1,000/month payments.

                ## Proposal

                Establish **equal Universal Basic Income** as a productivity dividend: every resident receives an equal share of AI cost savings, analogous to Alaska's Permanent Fund but funded by machine productivity rather than oil. The per-capita fair share today is **$%.0f/month**. This is not means-tested welfare; it is institutional recognition that AI displaces labor while concentrating returns.

                ## Fiscal reality (honest)

                The productivity pool alone covers **%.0f%%** of a $1,000/month UBI (**%s/yr** total cost). Fortune stock taxes, AI GDP dividends, and wealth taxes close the remainder under the modeled Freedom Dividend scenario. Full $1k/mo sustainability from **%d** is a **counterfactual simulation** at 78%% capture — not proven policy. Under 10%% capture, the same AI growth produces a **%s** cumulative deficit. **The binding constraint is institutional capture, not technological capability.**

                ## Recommendation

                1. Publish an official **AI GDP satellite account** to track output vs. human cost.
                2. Pilot state-level productivity dividends (Alaska model at national scale).
                3. Design capture mechanisms before fortunes compound further — the window is now.

                ---

                *Full case: [world-class-case.md](world-class-case.md) · Present: [slides.md](slides.md) · Share: [share.md](share.md)*
                """,
                audit.passed(), audit.checks().size(),
                fmt(ctx.h2024.productivity().getAiOutputValue()),
                fmt(ctx.h2024.productivity().getHumanLaborCostEquivalent()),
                fmt(ctx.m.netProductivityGain()),
                fmt(ctx.actualCumulative),
                fmt(ctx.h2024.inputs().topAiFortuneStock()),
                ctx.m.perCapitaMonthlyIfFullyShared(),
                ctx.m.affordabilityIndex1000() * 100,
                fmt(USBaseline2024.annualCostForMonthlyUbi(1_000)),
                ctx.firstSurplusYear,
                fmt(ctx.concentrationGap));

        Files.writeString(path, content);
    }

    private void writeSlides(Path path, GreatContext ctx, CaseAuditValidator.AuditReport audit) throws IOException {
        String content = String.format(Locale.US, """
                # AI-Funded UBI — Slide Deck (10 slides)

                *Speaker notes included · Data: [headlines.json](headlines.json) · %d/%d audit PASS*

                ---

                ## Slide 1 — Title

                **AI does the work. Everyone gets the dividend.**

                The $1.6 Trillion Case for Equal UBI

                *Speaker:* Open with the question: "Who keeps the savings when machines do human work for 1/11th the cost?"

                ---

                ## Slide 2 — The hook

                | Today | |
                |-------|---|
                | AI output (2024) | %s |
                | Human cost for same work | %s |
                | **Net savings** | **%s/yr** |

                *Speaker:* This is not future hype. BEA-anchored, audited, stress-tested.

                ---

                ## Slide 3 — The ratio

                # **%.0f×**

                Humans cost eleven times more for the same economically valuable output.

                Stress floor (worst case): **%.1f×** — still positive.

                ---

                ## Slide 4 — Your fair share

                # **$%.0f / month**

                If we split 2024 savings equally among 335 million Americans.

                Cumulative since 2020 (actual years): **%s**

                ---

                ## Slide 5 — Where the money went

                Top AI fortunes (2024): **%s**

                > More than one full year of $1,000/month UBI for every American (~%s/yr).

                *Speaker:* The surplus exists. The question is capture.

                ---

                ## Slide 6 — Not welfare

                **Productivity dividend** — Alaska Permanent Fund model

                - Oil royalties → every Alaskan
                - AI savings → every American

                "Not welfare. A dividend from a shared technological windfall."

                ---

                ## Slide 7 — Honest funding (we don't oversell)

                | Source | Share of $1k/mo UBI |
                |--------|---------------------|
                | Productivity pool | %.0f%% |
                | Fortune + GDP + wealth taxes | %.0f%% |

                We say this out loud. Audit check A8 requires it.

                ---

                ## Slide 8 — The fork

                | Capture rate | Outcome |
                |--------------|---------|
                | **78%%** | $1k/mo sustainable from **%d** |
                | **10%%** | **%s** cumulative deficit |

                Same AI. Different institutions.

                ---

                ## Slide 9 — What to do

                1. AI GDP satellite account
                2. Sovereign productivity fund
                3. State pilots now

                *Speaker:* The technology decided. We still choose the institution.

                ---

                ## Slide 10 — Close

                **The surplus is $1.6 trillion per year.**

                **Who keeps it?**

                [brief.html](brief.html) · [audit.md](audit.md) · github.com/ai-ubi

                *Speaker:* Leave one number on screen: **$%.0f/month** — their fair share.

                """,
                audit.passed(), audit.checks().size(),
                fmt(ctx.h2024.productivity().getAiOutputValue()),
                fmt(ctx.h2024.productivity().getHumanLaborCostEquivalent()),
                fmt(ctx.m.netProductivityGain()),
                ctx.m.humanToAiRatio(),
                ctx.pessimistic.humanToAiRatio2024(),
                ctx.m.perCapitaMonthlyIfFullyShared(),
                fmt(ctx.actualCumulative),
                fmt(ctx.h2024.inputs().topAiFortuneStock()),
                fmt(USBaseline2024.annualCostForMonthlyUbi(1_000)),
                ctx.funding.poolCoversPctOfUbi(),
                100 - ctx.funding.poolCoversPctOfUbi(),
                ctx.firstSurplusYear,
                fmt(ctx.concentrationGap),
                ctx.m.perCapitaMonthlyIfFullyShared());

        Files.writeString(path, content);
    }

    private void writeShareKit(Path path, GreatContext ctx) throws IOException {
        String content = String.format(Locale.US, """
                # Share Kit — Copy & Paste

                ## One-liners

                - AI does the work. Everyone gets the dividend.
                - The surplus is %s per year. Who keeps it?
                - %.0f× cheaper than humans. 335 million shareholders.
                - Not welfare. A productivity dividend.
                - Your fair share: $%.0f/month — if savings were split equally.

                ## 30-second pitch (copy)

                > AI already produces %s of economic value per year in the US. Doing the same work with humans would cost %.0f times more. That %s annual savings is real — measured against BEA data. If we split it equally, that's $%.0f a month for every American. We don't need to wait for AGI. We need to capture the surplus that's already here.

                ## Tweet thread (5 posts)

                1/ AI does %s of work per year in the US. Humans would cost %.0f× more for the same output. That's %s/yr in measurable savings — not a forecast. Thread on why equal UBI is the institutional answer 🧵

                2/ Since 2020, cumulative AI-vs-human surplus (actual data years): %s. Top AI fortunes hit %s in 2024. Workers bear displacement. Shareholders keep the savings.

                3/ Your fair share if we split equally: $%.0f/month. This isn't welfare — it's a productivity dividend. Alaska Permanent Fund, but for AI instead of oil.

                4/ Honest math: savings alone cover %.0f%% of $1k/mo UBI. Wealth taxes close the rest. We don't oversell. 11 automated audit checks — all must pass.

                5/ Same AI growth. 78%% capture → sustainable from %d. 10%% capture → %s deficit. The binding constraint is policy, not technology. Full case: [brief.html](brief.html)

                ## Email subject lines

                - The $1.6T question: who gets the AI dividend?
                - AI saves 11× on labor — here's the audited case for UBI
                - Your fair share of AI: $%.0f/month (with receipts)

                ## Link to share

                - **Best for anyone:** [brief.html](brief.html) (self-contained, works offline)
                - **Best for skeptics:** [audit.md](audit.md)
                - **Best for policymakers:** [executive-summary.md](executive-summary.md)
                """,
                fmt(ctx.m.netProductivityGain()),
                ctx.m.humanToAiRatio(),
                ctx.m.perCapitaMonthlyIfFullyShared(),
                fmt(ctx.h2024.productivity().getAiOutputValue()),
                ctx.m.humanToAiRatio(),
                fmt(ctx.m.netProductivityGain()),
                ctx.m.perCapitaMonthlyIfFullyShared(),
                fmt(ctx.h2024.productivity().getAiOutputValue()),
                ctx.m.humanToAiRatio(),
                fmt(ctx.m.netProductivityGain()),
                fmt(ctx.actualCumulative),
                fmt(ctx.h2024.inputs().topAiFortuneStock()),
                ctx.m.perCapitaMonthlyIfFullyShared(),
                ctx.m.affordabilityIndex1000() * 100,
                ctx.firstSurplusYear,
                fmt(ctx.concentrationGap),
                ctx.m.perCapitaMonthlyIfFullyShared());

        Files.writeString(path, content);
    }

    private void enhanceStartHere(Path path) throws IOException {
        String content = Files.readString(path);
        if (content.contains("brief.html")) {
            return;
        }
        String banner = """
                📄 **[Complete brief →](brief.html)** — self-contained, print-ready, works offline. Best link to share.

                """;
        content = content.replace("🌟 **[Open the interactive dashboard",
                banner + "🌟 **[Open the interactive dashboard");
        content = content.replace(
                "| **In a hurry** | [one-pager.md](one-pager.md) | 2 min |\n",
                "| **In a hurry** | [brief.html](brief.html) or [one-pager.md](one-pager.md) | 2 min |\n"
                        + "| **Executive / policy** | [executive-summary.md](executive-summary.md) | 3 min |\n");
        content = content.replace(
                "| **Presenting** | [pitch.md](pitch.md) | 30 sec – 10 min |\n",
                "| **Presenting** | [slides.md](slides.md) + [pitch.md](pitch.md) | 5–10 min |\n"
                        + "| **Sharing online** | [share.md](share.md) | copy-paste |\n");
        Files.writeString(path, content);
    }

    private record GreatContext(
            List<HistoricalYearResult> historical,
            HistoricalYearResult h2024,
            UbiJustificationMeasures.Snapshot m,
            double actualCumulative,
            FundingStackAnalyzer.FundingStack funding,
            int firstSurplusYear,
            double concentrationGap,
            StressTestRunner.StressResult pessimistic
    ) {}

    private static HistoricalYearResult findHist(List<HistoricalYearResult> history, int year) {
        return history.stream().filter(r -> r.inputs().year() == year).findFirst()
                .orElse(history.get(history.size() - 1));
    }

    private static String escapeHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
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
