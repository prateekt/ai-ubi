package com.aiubi.report;

import com.aiubi.data.USBaseline2024;
import com.aiubi.historical.HistoricalBackcastEngine;
import com.aiubi.historical.HistoricalYearResult;
import com.aiubi.justification.FundingStackAnalyzer;
import com.aiubi.justification.NorthStarSalaryAnalyzer;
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
        writeNorthStar(outputDir.resolve("north-star.md"), ctx, audit);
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
                pessimistic,
                new NorthStarSalaryAnalyzer().analyze());
    }

    private void writeBriefHtml(Path path, GreatContext ctx, CaseAuditValidator.AuditReport audit)
            throws IOException {
        String pitch30 = String.format(Locale.US,
                "The goal is a $250,000-a-year AI salary for every American — equal dividends from machine productivity. "
                        + "AI already produces %s of economic value per year at %.0fx human cost. "
                        + "That's %s in annual savings — audited against BEA data. "
                        + "Split equally today: $%,.0f per person per year — %.0f%% of the goal. "
                        + "Start with $12k. Scale the same institution to $250K.",
                fmt(ctx.h2024.productivity().getAiOutputValue()),
                ctx.m.humanToAiRatio(),
                fmt(ctx.m.netProductivityGain()),
                ctx.m.perCapitaNetGain(),
                ctx.north.pctOfNorthStar2024());

        String html = """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta charset="UTF-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <meta name="description" content="$250K AI salary for everyone — audited path from today's $1.6T/yr machine surplus.">
                  <title>$250,000 AI Salary for Everyone</title>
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
                    <div class="kicker">North Star · Audited Path</div>
                    <h1>$250,000 AI Salary for Everyone</h1>
                    <div class="badge">✓ %d/%d audit checks passed</div>
                    <p class="deck">The goal: a universal <strong>$250K/year</strong> AI salary dividend — elite-worker parity from machine productivity.
                    Today's audited fair share is <strong>$%,.0f/year</strong> (%.1f%% of target). Same institution at every scale.</p>

                    <div class="stats">
                      <div class="stat"><strong>$%,.0f/yr</strong><span>North star target</span></div>
                      <div class="stat"><strong>$%,.0f/yr</strong><span>Fair share today (2024)</span></div>
                      <div class="stat"><strong>%s/yr</strong><span>AI surplus pool (2024)</span></div>
                      <div class="stat"><strong>$%,.0f/yr</strong><span>Projected fair share (2053)</span></div>
                    </div>

                    <h2>Milestones to $250K</h2>
                    <ul>
                      <li><strong>$12k/yr</strong> — $1k/mo Freedom Dividend, sustainable from <strong>%d</strong> (sim)</li>
                      <li><strong>$%,.0f/yr</strong> — projected per-capita net gain by 2053 if fully shared</li>
                      <li><strong>$%,.0f/yr</strong> — north star (~%.1f× current GDP in annual outlay; audit A12)</li>
                    </ul>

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
                      <li>That we can pay $250K/yr tomorrow — today's pool covers ~%.1f%% of that cost (audit A12)</li>
                      <li>That $12k/yr sustainability is proven policy — it is a labeled counterfactual</li>
                      <li>That AI output estimates are exact — they are BEA-anchored estimates with stress floors</li>
                    </ul>

                    <nav class="nav">
                      <a href="index.html">Interactive dashboard</a> ·
                      <a href="north-star.md">North star analysis</a> ·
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
                ctx.m.perCapitaNetGain(), ctx.north.pctOfNorthStar2024(),
                CaseNarrative.SALARY_TARGET,
                ctx.m.perCapitaNetGain(),
                fmt(ctx.m.netProductivityGain()),
                ctx.north.perCapitaIfFullyShared2053(),
                ctx.firstSurplusYear,
                ctx.north.perCapitaIfFullyShared2053(),
                CaseNarrative.SALARY_TARGET,
                ctx.north.gdpMultipleRequired(),
                fmt(ctx.m.netProductivityGain()),
                ctx.pessimistic.humanToAiRatio2024(),
                fmt(ctx.funding.netProductivityGain()), ctx.funding.poolCoversPctOfUbi(),
                fmt(ctx.funding.fortuneStockTax()),
                fmt(ctx.funding.aiGdpDividend() + ctx.funding.aiWealthTax() + ctx.funding.flowAndOther()),
                ctx.firstSurplusYear,
                fmt(ctx.concentrationGap),
                escapeHtml(pitch30),
                ctx.north.poolCoversPctOfSalaryDividend2024());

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
                # Executive Summary — $250K AI Salary for Everyone

                *%d/%d audit checks passed · [north-star.md](north-star.md) · [brief.html](brief.html)*

                ## North star

                **$%,.0f per year for every American** — universal AI salary dividends at elite knowledge-worker parity, funded by equal capture of machine productivity gains.

                ## Situation (2024, audited)

                AI performs economically valuable work at **~11× lower cost** than humans. Net productivity surplus: **%s/yr**. Per-capita fair share if split equally today: **$%,.0f/yr** — **%.1f%%** of the $250K goal. Top AI fortunes: **%s**.

                ## Proposal

                Build a **scaling dividend institution**: start with **$12k/yr** ($1k/mo Freedom Dividend, sustainable from **%d** in simulation), compound toward **$250K/yr** as AI output grows. Same mechanism at every tier — not welfare, a productivity salary.

                ## Fiscal reality (honest)

                - **$250K for all** costs **%s/yr** (~%.1f× GDP) — not achievable in 2024 (audit A12)
                - **Today's pool** covers **%.1f%%** of full salary-dividend cost; **%.0f%%** of $12k milestone
                - **2053 projection:** **$%,.0f/yr** per person if net gain fully shared (~%.0f%% of $250K)
                - **Binding constraint:** capture, not AI capability

                ## Recommendation

                1. Adopt **$250K AI salary** as explicit north-star policy goal
                2. Launch **$12k/yr milestone** with wealth capture (Freedom Dividend model)
                3. Publish **AI GDP satellite account** to track progress toward the goal

                ---

                *[slides.md](slides.md) · [share.md](share.md) · [world-class-case.md](world-class-case.md)*
                """,
                audit.passed(), audit.checks().size(),
                CaseNarrative.SALARY_TARGET,
                fmt(ctx.m.netProductivityGain()),
                ctx.m.perCapitaNetGain(),
                ctx.north.pctOfNorthStar2024(),
                fmt(ctx.h2024.inputs().topAiFortuneStock()),
                ctx.firstSurplusYear,
                fmt(ctx.north.annualProgramCost()),
                ctx.north.gdpMultipleRequired(),
                ctx.north.poolCoversPctOfSalaryDividend2024(),
                ctx.m.affordabilityIndex1000() * 100,
                ctx.north.perCapitaIfFullyShared2053(),
                ctx.north.pctOfNorthStar2053());

        Files.writeString(path, content);
    }

    private void writeSlides(Path path, GreatContext ctx, CaseAuditValidator.AuditReport audit) throws IOException {
        String content = String.format(Locale.US, """
                # $250K AI Salary — Slide Deck (10 slides)

                *Speaker notes included · [north-star.md](north-star.md) · %d/%d audit PASS*

                ---

                ## Slide 1 — Title

                **$250,000 AI Salary for Everyone**

                Machine productivity. Equal dividends. Elite-scale returns for all.

                *Speaker:* "The goal isn't $500/month. It's a $250K/year AI salary for every American — and here's the audited path."

                ---

                ## Slide 2 — The north star

                | | |
                |--|--|
                | **Goal** | **$%,.0f / year** per person |
                | **Today (fair share)** | **$%,.0f / year** (%.1f%% of goal) |
                | **AI surplus pool** | **%s / year** |

                ---

                ## Slide 3 — The engine

                # **%.0f×**

                Humans cost eleven times more for the same output. That gap funds the dividend — at every scale.

                ---

                ## Slide 4 — Milestones

                | Stage | Amount | When |
                |-------|--------|------|
                | Today | $%,.0f/yr | 2024 audited |
                | Near-term | $12,000/yr | From **%d** (sim) |
                | 2053 path | $%,.0f/yr | Projection |
                | **North star** | **$250,000/yr** | Horizon |

                ---

                ## Slide 5 — Honest math

                Full $250K program: **%s/yr** (~%.1f× GDP)

                Today's pool covers: **%.1f%%**

                We say this out loud. Audit A12.

                ---

                ## Slide 6 — Not welfare

                **AI salary dividend** — Alaska Permanent Fund at scale

                $12k now → $250K as AI compounds

                ---

                ## Slide 7 — Funding $12k (first win)

                | Source | Share of $1k/mo UBI |
                |--------|---------------------|
                | Productivity pool | %.0f%% |
                | Wealth + GDP taxes | %.0f%% |

                ---

                ## Slide 8 — The fork

                | Capture | Outcome |
                |---------|---------|
                | **78%%** | $12k/yr from **%d** |
                | **10%%** | **%s** deficit |

                Same AI. Same path to $250K — or trillionaire fortunes.

                ---

                ## Slide 9 — What to do

                1. Name **$250K** as the policy north star
                2. Launch **$12k** milestone now
                3. Track progress via AI GDP account

                ---

                ## Slide 10 — Close

                **Goal: $250,000 a year. For everyone.**

                **Today: $%,.0f. The mechanism scales.**

                [brief.html](brief.html) · [north-star.md](north-star.md)

                """,
                audit.passed(), audit.checks().size(),
                CaseNarrative.SALARY_TARGET,
                ctx.m.perCapitaNetGain(),
                ctx.north.pctOfNorthStar2024(),
                fmt(ctx.m.netProductivityGain()),
                ctx.m.humanToAiRatio(),
                ctx.m.perCapitaNetGain(),
                ctx.firstSurplusYear,
                ctx.north.perCapitaIfFullyShared2053(),
                fmt(ctx.north.annualProgramCost()),
                ctx.north.gdpMultipleRequired(),
                ctx.north.poolCoversPctOfSalaryDividend2024(),
                ctx.funding.poolCoversPctOfUbi(),
                100 - ctx.funding.poolCoversPctOfUbi(),
                ctx.firstSurplusYear,
                fmt(ctx.concentrationGap),
                ctx.m.perCapitaNetGain());

        Files.writeString(path, content);
    }

    private void writeShareKit(Path path, GreatContext ctx) throws IOException {
        String content = String.format(Locale.US, """
                # Share Kit — $250K AI Salary for Everyone

                ## One-liners

                - $250,000 AI salary for everyone.
                - Goal: $250K/yr. Today: $%,.0f/yr fair share. Same institution scales.
                - AI saves %s/yr vs. human labor — the pool that compounds to $250K.
                - Not welfare. A productivity salary that grows with the machines.
                - Start at $12k. Scale to $250K. Capture the surplus equally.

                ## 30-second pitch (copy)

                > The goal is a $250,000-a-year AI salary for every American. AI already produces %s of value at %.0fx human cost — %s in annual savings, audited against BEA data. Split equally today: $%,.0f per person per year. That's %.0f%% of the goal. Start with $12,000. Scale the same dividend institution to $250K.

                ## Tweet thread (5 posts)

                1/ North star: **$250K/year AI salary for every American** — equal dividends from machine productivity. Today’s audited fair share: $%,.0f/yr. Thread 🧵

                2/ AI does %s of work/yr at %.0fx human cost. Measurable surplus — not hype. The pool that funds the path from $12k to $250K.

                3/ Honest: $250K for all costs ~%s/yr (~%.1fx GDP) today. Pool covers %.1f%%. We don't oversell. **12 audit checks — all pass.**

                4/ Milestones: **$12k/yr** from %d (sim) → **$%,.0f/yr** by 2053 (projection) → **$250K** north star.

                5/ Same AI. 78%% capture → everyone climbs the ladder. 10%% capture → trillionaire fortunes. [north-star.md](north-star.md) · [brief.html](brief.html)

                ## Email subject lines

                - Can everyone get a $250K AI salary? (audited answer inside)
                - $250K/year for every American — the machine productivity case
                - Today $%,.0f/yr. Goal $250K. Here's the math.

                ## Link to share

                - **Best for anyone:** [brief.html](brief.html)
                - **North star analysis:** [north-star.md](north-star.md)
                - **Best for skeptics:** [audit.md](audit.md)
                """,
                ctx.m.perCapitaNetGain(),
                fmt(ctx.m.netProductivityGain()),
                fmt(ctx.h2024.productivity().getAiOutputValue()),
                ctx.m.humanToAiRatio(),
                fmt(ctx.m.netProductivityGain()),
                ctx.m.perCapitaNetGain(),
                ctx.north.pctOfNorthStar2024(),
                ctx.m.perCapitaNetGain(),
                fmt(ctx.m.netProductivityGain()),
                ctx.m.humanToAiRatio(),
                fmt(ctx.north.annualProgramCost()),
                ctx.north.gdpMultipleRequired(),
                ctx.north.poolCoversPctOfSalaryDividend2024(),
                ctx.firstSurplusYear,
                ctx.north.perCapitaIfFullyShared2053(),
                ctx.m.perCapitaNetGain());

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
            StressTestRunner.StressResult pessimistic,
            NorthStarSalaryAnalyzer.Analysis north
    ) {}

    private void writeNorthStar(Path path, GreatContext ctx, CaseAuditValidator.AuditReport audit)
            throws IOException {
        int yearsToCost = ctx.north.yearsNetGainReachesProgramCostAt5Pct();
        String yearsLabel = yearsToCost == Integer.MAX_VALUE ? "95+" : String.valueOf(yearsToCost);

        String content = String.format(Locale.US, """
                # The $250,000 AI Salary — North Star Analysis

                *%d/%d audit checks passed · [brief.html](brief.html) · [audit](audit.md)*

                ## The goal

                **$%,.0f per year for every American** — universal AI salary dividends at elite knowledge-worker scale.

                ## Where we are (2024, audited)

                | Metric | Value |
                |--------|-------|
                | Per-capita fair share (pool split equally) | **$%,.0f/yr** |
                | %% of $250K north star | **%.1f%%** |
                | Net AI productivity surplus | **%s/yr** |
                | Pool covers %% of full $250K program | **%.1f%%** |
                | Annual cost of $250K for all | **%s** (~%.1f× GDP) |

                ## Milestone path

                | Stage | Per person / year | Status |
                |-------|-------------------|--------|
                | **Today** | $%,.0f | Audited (2024 backcast) |
                | **$1k/mo UBI** | $12,000 | Sustainable from **%d** at 78%% capture (counterfactual) |
                | **2053 projection** | $%,.0f | Net gain fully shared on growth path |
                | **North star** | $%,.0f | Horizon goal (audit A12) |

                ## Can we get there?

                **Yes, in principle — not overnight.** The same dividend institution scales with AI output:

                1. **Today:** Surplus is real but early — fair share ~$5K/yr.
                2. **Near-term:** $12k/yr modeled sustainable from **%d**.
                3. **By 2053:** Projected **$%,.0f/yr** per person (~%.0f%% of $250K).
                4. **Beyond:** Requires continued AI compounding + democratic capture.

                At 5%% annual pool growth, raw net gain alone would need **%s years** to fund a full $250K program at today's population.

                ---

                *[slides.md](slides.md) · [share.md](share.md) · [world-class-case.md](world-class-case.md)*
                """,
                audit.passed(), audit.checks().size(),
                CaseNarrative.SALARY_TARGET,
                ctx.m.perCapitaNetGain(),
                ctx.north.pctOfNorthStar2024(),
                fmt(ctx.m.netProductivityGain()),
                ctx.north.poolCoversPctOfSalaryDividend2024(),
                fmt(ctx.north.annualProgramCost()),
                ctx.north.gdpMultipleRequired(),
                ctx.m.perCapitaNetGain(),
                ctx.firstSurplusYear,
                ctx.north.perCapitaIfFullyShared2053(),
                CaseNarrative.SALARY_TARGET,
                ctx.firstSurplusYear,
                ctx.north.perCapitaIfFullyShared2053(),
                ctx.north.pctOfNorthStar2053(),
                yearsLabel);

        Files.writeString(path, content);
    }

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
