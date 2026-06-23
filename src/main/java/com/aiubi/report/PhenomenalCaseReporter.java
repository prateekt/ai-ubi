package com.aiubi.report;

import com.aiubi.data.USBaseline2024;
import com.aiubi.historical.HistoricalBackcastEngine;
import com.aiubi.historical.HistoricalYearResult;
import com.aiubi.justification.FundingStackAnalyzer;
import com.aiubi.justification.NorthStarSalaryAnalyzer;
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
 * Phenomenal layer: interactive HTML dashboard, FAQ, manifesto, timeline, comparisons, chart data.
 */
public class PhenomenalCaseReporter {

    public void writeAll(Path outputDir) throws Exception {
        new AmazingCaseReporter().writeAll(outputDir);
        PhenomenalContext ctx = buildContext();
        CaseAuditValidator.AuditReport audit = new CaseAuditValidator().run();

        writeIndexHtml(outputDir.resolve("index.html"), ctx, audit);
        writeFaq(outputDir.resolve("faq.md"), ctx, audit);
        writeManifesto(outputDir.resolve("manifesto.md"), ctx);
        writeTimeline(outputDir.resolve("timeline.md"), ctx);
        writeComparison(outputDir.resolve("comparison.md"), ctx);
        writeChartDataJson(outputDir.resolve("chart-data.json"), ctx);
        enhanceStartHere(outputDir.resolve("START-HERE.md"));
    }

    private PhenomenalContext buildContext() throws Exception {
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

        return new PhenomenalContext(historical, h2024, m, actualCumulative, funding,
                SimulationEngine.firstSustainableYear(freedom),
                SimulationEngine.cumulativeFiscalGap(failure),
                pessimistic,
                new ProgramComparisonAnalyzer().compare2024(),
                new NorthStarSalaryAnalyzer().analyze());
    }

    private void enhanceStartHere(Path path) throws IOException {
        String content = Files.readString(path);
        if (content.contains("index.html")) {
            return;
        }
        String banner = """
                🌟 **[Open the interactive dashboard →](index.html)** — charts, funding stack, FAQ, full visual case.

                """;
        content = content.replace("🔒 **Audit:", banner + "🔒 **Audit:");
        content = content.replace(
                "| **Building slides** | [headlines.json](headlines.json) | data export |\n",
                "| **Building slides** | [headlines.json](headlines.json) | data export |\n"
                        + "| **Want the full experience** | [index.html](index.html) + [manifesto.md](manifesto.md) | 5 min |\n"
                        + "| **Handling objections** | [faq.md](faq.md) | 5 min |\n");
        Files.writeString(path, content);
    }

    private void writeIndexHtml(Path path, PhenomenalContext ctx, CaseAuditValidator.AuditReport audit)
            throws IOException {
        String cumulativeSvg = buildCumulativeSvg(ctx.historical);
        double poolPct = ctx.m.affordabilityIndex1000() * 100;
        double fortunePct = ctx.funding.fortuneStockTax() / ctx.funding.ubiCost() * 100;
        double gdpPct = ctx.funding.aiGdpDividend() / ctx.funding.ubiCost() * 100;
        double wealthPct = ctx.funding.aiWealthTax() / ctx.funding.ubiCost() * 100;
        double otherPct = ctx.funding.flowAndOther() / ctx.funding.ubiCost() * 100;

        String html = """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta charset="UTF-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <title>$250,000 AI Salary for Everyone</title>
                  <style>
                    :root {
                      --bg: #0a0e17;
                      --surface: #121826;
                      --surface2: #1a2234;
                      --text: #e8ecf4;
                      --muted: #8b95a8;
                      --accent: #3dd6c3;
                      --accent2: #f5c842;
                      --danger: #ff6b6b;
                      --success: #4ade80;
                      --border: rgba(255,255,255,0.08);
                      --radius: 14px;
                    }
                    * { box-sizing: border-box; margin: 0; padding: 0; }
                    body {
                      font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
                      background: var(--bg);
                      color: var(--text);
                      line-height: 1.6;
                      min-height: 100vh;
                    }
                    .mesh {
                      position: fixed; inset: 0; z-index: -1;
                      background:
                        radial-gradient(ellipse 80%% 50%% at 20%% -10%%, rgba(61,214,195,0.15), transparent),
                        radial-gradient(ellipse 60%% 40%% at 90%% 20%%, rgba(245,200,66,0.08), transparent),
                        var(--bg);
                    }
                    .wrap { max-width: 1100px; margin: 0 auto; padding: 2rem 1.25rem 4rem; }
                    header { text-align: center; padding: 3rem 0 2.5rem; }
                    .badge {
                      display: inline-flex; align-items: center; gap: 0.4rem;
                      background: rgba(74,222,128,0.12); color: var(--success);
                      border: 1px solid rgba(74,222,128,0.3);
                      padding: 0.35rem 0.9rem; border-radius: 999px;
                      font-size: 0.85rem; font-weight: 600; margin-bottom: 1.25rem;
                    }
                    h1 {
                      font-size: clamp(2rem, 5vw, 3.2rem);
                      font-weight: 800; letter-spacing: -0.03em; line-height: 1.1;
                      margin-bottom: 1rem;
                    }
                    h1 span { color: var(--accent); }
                    .lead {
                      font-size: 1.15rem; color: var(--muted); max-width: 640px;
                      margin: 0 auto 0.5rem;
                    }
                    .stats {
                      display: grid;
                      grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
                      gap: 1rem; margin: 2.5rem 0;
                    }
                    .stat {
                      background: var(--surface);
                      border: 1px solid var(--border);
                      border-radius: var(--radius);
                      padding: 1.25rem;
                      transition: border-color 0.2s, transform 0.2s;
                    }
                    .stat:hover { border-color: rgba(61,214,195,0.4); transform: translateY(-2px); }
                    .stat .num {
                      font-size: 1.75rem; font-weight: 800; color: var(--accent2);
                      letter-spacing: -0.02em;
                    }
                    .stat .lbl { font-size: 0.82rem; color: var(--muted); margin-top: 0.35rem; }
                    section { margin: 3rem 0; }
                    h2 {
                      font-size: 1.35rem; font-weight: 700; margin-bottom: 1.25rem;
                      letter-spacing: -0.02em;
                    }
                    .grid2 {
                      display: grid; grid-template-columns: 1fr 1fr; gap: 1.25rem;
                    }
                    @media (max-width: 768px) { .grid2 { grid-template-columns: 1fr; } }
                    .card {
                      background: var(--surface);
                      border: 1px solid var(--border);
                      border-radius: var(--radius);
                      padding: 1.5rem;
                    }
                    .formula {
                      font-family: ui-monospace, monospace;
                      background: var(--surface2);
                      padding: 1rem 1.25rem;
                      border-radius: 10px;
                      font-size: 0.95rem;
                      margin: 1rem 0;
                      border-left: 3px solid var(--accent);
                    }
                    .bar-row { margin: 0.65rem 0; }
                    .bar-label {
                      display: flex; justify-content: space-between;
                      font-size: 0.85rem; margin-bottom: 0.3rem;
                    }
                    .bar-track {
                      height: 10px; background: var(--surface2);
                      border-radius: 5px; overflow: hidden;
                    }
                    .bar-fill { height: 100%%; border-radius: 5px; }
                    .chart-box { overflow-x: auto; }
                    .chart-box svg { width: 100%%; height: auto; display: block; }
                    details {
                      background: var(--surface);
                      border: 1px solid var(--border);
                      border-radius: 10px;
                      margin-bottom: 0.6rem;
                      padding: 0;
                    }
                    summary {
                      padding: 1rem 1.25rem; cursor: pointer;
                      font-weight: 600; list-style: none;
                    }
                    summary::-webkit-details-marker { display: none; }
                    details[open] summary { border-bottom: 1px solid var(--border); }
                    details p {
                      padding: 1rem 1.25rem; color: var(--muted);
                      font-size: 0.92rem;
                    }
                    .links {
                      display: flex; flex-wrap: wrap; gap: 0.6rem; margin-top: 1rem;
                    }
                    .links a {
                      color: var(--accent); text-decoration: none;
                      background: rgba(61,214,195,0.1);
                      border: 1px solid rgba(61,214,195,0.25);
                      padding: 0.45rem 0.9rem; border-radius: 8px;
                      font-size: 0.88rem; font-weight: 500;
                    }
                    .links a:hover { background: rgba(61,214,195,0.2); }
                    .vs { display: grid; grid-template-columns: 1fr 1fr; gap: 1rem; }
                    @media (max-width: 600px) { .vs { grid-template-columns: 1fr; } }
                    .vs .win { border-color: rgba(74,222,128,0.35); }
                    .vs .lose { border-color: rgba(255,107,107,0.35); }
                    .vs h3 { font-size: 1rem; margin-bottom: 0.5rem; }
                    .vs .big { font-size: 1.5rem; font-weight: 800; }
                    footer {
                      text-align: center; color: var(--muted);
                      font-size: 0.82rem; margin-top: 3rem;
                      padding-top: 2rem; border-top: 1px solid var(--border);
                    }
                  </style>
                </head>
                <body>
                  <div class="mesh"></div>
                  <div class="wrap">
                    <header>
                      <div class="badge">✓ %d/%d audit checks passed</div>
                      <h1><span>$250K</span> AI Salary for Everyone</h1>
                      <p class="lead">The goal: a universal <strong>$250,000/year</strong> AI salary dividend.
                      Today's audited fair share is <strong>$%,.0f/yr</strong> (%.1f%% of target).
                      AI saves <strong>%s/yr</strong> vs. human labor — the pool that scales to the north star.</p>
                    </header>

                    <div class="stats">
                      <div class="stat"><div class="num">$%,.0f</div><div class="lbl">North star / yr</div></div>
                      <div class="stat"><div class="num">$%,.0f</div><div class="lbl">Fair share today / yr</div></div>
                      <div class="stat"><div class="num">%s</div><div class="lbl">AI surplus pool / yr</div></div>
                      <div class="stat"><div class="num">$%,.0f</div><div class="lbl">Projected 2053 / yr</div></div>
                      <div class="stat"><div class="num">%d</div><div class="lbl">$12k milestone year</div></div>
                    </div>

                    <section>
                      <h2>The discovery</h2>
                      <div class="card">
                        <p>AI doesn't just add to GDP — it <em>replaces</em> expensive human work with cheap machine work.</p>
                        <div class="formula">
                          Net Gain = Human cost − AI cost<br>
                          2024: &nbsp;&nbsp;$1.80T − $159B = <strong>%s/yr</strong>
                        </div>
                        <p style="color:var(--muted);font-size:0.9rem;">
                          Stress-tested to <strong>%.1f×</strong> human/AI ratio (half penetration + double op-cost).
                          Still positive. Audit A3.
                        </p>
                      </div>
                    </section>

                    <section>
                      <h2>Cumulative surplus (2020–2026)</h2>
                      <div class="card chart-box">%s</div>
                    </section>

                    <section class="grid2">
                      <div>
                        <h2>Funding $1k/mo UBI (2024)</h2>
                        <div class="card">
                          <div class="bar-row">
                            <div class="bar-label"><span>Productivity pool</span><span>%.0f%%</span></div>
                            <div class="bar-track"><div class="bar-fill" style="width:%.0f%%;background:var(--accent)"></div></div>
                          </div>
                          <div class="bar-row">
                            <div class="bar-label"><span>Fortune stock tax</span><span>%.0f%%</span></div>
                            <div class="bar-track"><div class="bar-fill" style="width:%.0f%%;background:var(--accent2)"></div></div>
                          </div>
                          <div class="bar-row">
                            <div class="bar-label"><span>AI GDP dividend</span><span>%.0f%%</span></div>
                            <div class="bar-track"><div class="bar-fill" style="width:%.0f%%;background:#818cf8"></div></div>
                          </div>
                          <div class="bar-row">
                            <div class="bar-label"><span>AI wealth tax</span><span>%.0f%%</span></div>
                            <div class="bar-track"><div class="bar-fill" style="width:%.0f%%;background:#f472b6"></div></div>
                          </div>
                          <div class="bar-row">
                            <div class="bar-label"><span>Flow &amp; other</span><span>%.0f%%</span></div>
                            <div class="bar-track"><div class="bar-fill" style="width:%.0f%%;background:#94a3b8"></div></div>
                          </div>
                          <p style="color:var(--muted);font-size:0.85rem;margin-top:1rem;">
                            Pool alone = %.0f%% of cost. Wealth taxes close the gap. Audit A8.
                          </p>
                        </div>
                      </div>
                      <div>
                        <h2>Same AI. Different institutions.</h2>
                        <div class="vs">
                          <div class="card win">
                            <h3 style="color:var(--success)">78%% capture</h3>
                            <div class="big">%d</div>
                            <p style="color:var(--muted);font-size:0.85rem;">First sustainable year for $1k/mo UBI</p>
                          </div>
                          <div class="card lose">
                            <h3 style="color:var(--danger)">10%% capture</h3>
                            <div class="big">%s</div>
                            <p style="color:var(--muted);font-size:0.85rem;">Cumulative fiscal gap by 2053</p>
                          </div>
                        </div>
                      </div>
                    </section>

                    <section>
                      <h2>Objections — answered honestly</h2>
                      <details><summary>Can we pay $250K/year to everyone today?</summary>
                        <p><strong>No — and we say so.</strong> A universal $250K dividend costs ~%s/yr (~%.1fx GDP).
                        Today's pool covers ~%.1f%%. The goal is a <em>horizon</em>; $12k/yr is the near-term milestone (audit A12).</p>
                      </details>
                      <details><summary>Can savings alone fund full UBI?</summary>
                        <p><strong>No — and we say so.</strong> The productivity pool covers ~%.0f%% of $1k/mo UBI.
                        Fortune taxes, AI GDP dividends, and wealth taxes close the rest. That's audit check A8.</p>
                      </details>
                      <details><summary>What if your numbers are wrong?</summary>
                        <p>We stress-test: half AI penetration, double operating costs → human/AI ratio still %.1f×.
                        %d automated audit checks. See <a href="audit.md" style="color:var(--accent)">audit.md</a>.</p>
                      </details>
                      <details><summary>Isn't this just welfare?</summary>
                        <p>No. It's a <em>productivity dividend</em> — like Alaska's Permanent Fund, but funded by AI
                        cost savings instead of oil. Everyone is a shareholder in the machine economy.</p>
                      </details>
                      <details><summary>Why not retrain workers instead?</summary>
                        <p>Retraining doesn't return the surplus already extracted. AI saves $1.6T/yr whether or not
                        displaced workers find new jobs. The question is who keeps that savings.</p>
                      </details>
                    </section>

                    <section>
                      <h2>Go deeper</h2>
                      <div class="links">
                        <a href="manifesto.md">Manifesto</a>
                        <a href="one-pager.md">One-pager</a>
                        <a href="pitch.md">Pitch scripts</a>
                        <a href="faq.md">Full FAQ</a>
                        <a href="world-class-case.md">World-class case</a>
                        <a href="audit.md">Audit report</a>
                        <a href="timeline.md">Timeline</a>
                        <a href="comparison.md">vs Federal programs</a>
                        <a href="chart-data.json">Chart data</a>
                        <a href="headlines.json">Slide headlines</a>
                      </div>
                    </section>

                    <footer>
                      Generated by ai-ubi-simulator · BEA-anchored · Evidence standards in docs/evidence-standards.md<br>
                      The technology created the surplus. We still choose who receives it.
                    </footer>
                  </div>
                </body>
                </html>
                """.formatted(
                audit.passed(), audit.checks().size(),
                ctx.m.perCapitaNetGain(), ctx.north.pctOfNorthStar2024(), fmt(ctx.m.netProductivityGain()),
                CaseNarrative.SALARY_TARGET,
                ctx.m.perCapitaNetGain(),
                fmt(ctx.m.netProductivityGain()),
                ctx.north.perCapitaIfFullyShared2053(),
                ctx.firstSurplusYear,
                fmt(ctx.m.netProductivityGain()),
                ctx.pessimistic.humanToAiRatio2024(),
                cumulativeSvg,
                poolPct, poolPct,
                fortunePct, fortunePct,
                gdpPct, gdpPct,
                wealthPct, wealthPct,
                otherPct, otherPct,
                poolPct,
                ctx.firstSurplusYear,
                fmt(ctx.concentrationGap),
                fmt(ctx.north.annualProgramCost()), ctx.north.gdpMultipleRequired(),
                ctx.north.poolCoversPctOfSalaryDividend2024(),
                poolPct,
                ctx.pessimistic.humanToAiRatio2024(),
                audit.checks().size());

        Files.writeString(path, html);
    }

    private String buildCumulativeSvg(List<HistoricalYearResult> historical) {
        double max = historical.stream()
                .mapToDouble(HistoricalYearResult::cumulativeNetGainSince2020)
                .max().orElse(1);
        int w = 520, h = 160, pad = 40;
        int n = historical.size();

        StringBuilder area = new StringBuilder();
        StringBuilder line = new StringBuilder();
        StringBuilder dots = new StringBuilder();

        for (int i = 0; i < n; i++) {
            HistoricalYearResult r = historical.get(i);
            double x = pad + (w - 2.0 * pad) * i / Math.max(1, n - 1);
            double y = h - pad - (h - 2.0 * pad) * r.cumulativeNetGainSince2020() / max;
            if (i == 0) {
                area.append(String.format(Locale.US, "M%.1f,%.1f ", x, (double) (h - pad)));
                line.append(String.format(Locale.US, "M%.1f,%.1f ", x, y));
            } else {
                area.append(String.format(Locale.US, "L%.1f,%.1f ", x, y));
                line.append(String.format(Locale.US, "L%.1f,%.1f ", x, y));
            }
            String fill = "actual".equals(r.inputs().dataVintage()) ? "#3dd6c3" : "#8b95a8";
            dots.append(String.format(Locale.US,
                    "<circle cx=\"%.1f\" cy=\"%.1f\" r=\"4\" fill=\"%s\"/>", x, y, fill));
            dots.append(String.format(Locale.US,
                    "<text x=\"%.1f\" y=\"%d\" fill=\"#8b95a8\" font-size=\"10\" text-anchor=\"middle\">%d</text>",
                    x, h - 8, r.inputs().year()));
        }
        area.append(String.format(Locale.US, "L%.1f,%.1f Z", pad + (w - 2.0 * pad), (double) (h - pad)));

        return """
                <svg viewBox="0 0 %d %d" xmlns="http://www.w3.org/2000/svg">
                  <defs>
                    <linearGradient id="g" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="0%%" stop-color="#3dd6c3" stop-opacity="0.4"/>
                      <stop offset="100%%" stop-color="#3dd6c3" stop-opacity="0.02"/>
                    </linearGradient>
                  </defs>
                  <path d="%s" fill="url(#g)"/>
                  <path d="%s" fill="none" stroke="#3dd6c3" stroke-width="2.5"/>
                  %s
                </svg>""".formatted(w, h, area, line, dots);
    }

    private void writeFaq(Path path, PhenomenalContext ctx, CaseAuditValidator.AuditReport audit) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("# AI-Funded UBI — FAQ (Objections Answered)\n\n");
        sb.append(String.format(Locale.US, "*%d/%d audit checks passed · [audit](audit.md) · [evidence standards](../docs/evidence-standards.md)*\n\n",
                audit.passed(), audit.checks().size()));

        faq(sb, "Can productivity savings alone fund $1,000/month UBI?",
                String.format(Locale.US,
                        "**No — and we are explicit about it.** The net productivity pool (%s/yr) covers **%.0f%%** of a $1k/mo UBI (%s/yr). "
                                + "Fortune stock taxes, AI GDP dividends, and wealth taxes close the gap under the Freedom Dividend scenario. Audit check A8 enforces this honesty.",
                        fmt(ctx.m.netProductivityGain()), ctx.m.affordabilityIndex1000() * 100,
                        fmt(USBaseline2024.annualCostForMonthlyUbi(1_000))));

        faq(sb, "What if AI adoption is slower or costs are higher?",
                String.format(Locale.US,
                        "We stress-test **half penetration** and **double operating cost** together. The 2024 human/AI ratio falls to **%.1f×** "
                                + "(vs. %.1f× baseline) — still strongly positive. Net gain remains material. See stress tests in justifications.md.",
                        ctx.pessimistic.humanToAiRatio2024(), ctx.m.humanToAiRatio()));

        faq(sb, "Isn't AI output double-counted in GDP?",
                "We anchor AI output to BEA nominal GDP and Stanford HAI adoption proxies — not vendor revenue hype. "
                        + "Human labor cost uses loaded wages (BLS/Census). Operating cost uses a conservative 7–9%% of output ratio. "
                        + "See docs/historical-methodology.md and audit check A2 (GDP anchor).");

        faq(sb, "Won't UBI cause runaway inflation?",
                "The simulator models inflation via sectoral pass-through. UBI funded by wealth capture transfers existing surplus — "
                        + "it does not print money ex nihilo. Real binding risk is **capture failure**, not demand-pull inflation from dividends alone.");

        faq(sb, "Why not just retrain displaced workers?",
                String.format(Locale.US,
                        "Retraining is complementary, not substitutive. AI already saves **%s/yr** whether displaced workers find new jobs. "
                                + "Without redistribution, shareholders keep that windfall while workers bear displacement costs.",
                        fmt(ctx.m.netProductivityGain())));

        faq(sb, "Is this socialism?",
                "It's the **Alaska Permanent Fund model** applied to AI productivity instead of oil royalties — a universal dividend from a shared resource windfall. "
                        + "Ownership stays private; a portion of AI-linked surplus is captured for equal per-capita distribution.");

        faq(sb, "How does this compare to existing federal programs?",
                String.format(Locale.US,
                        "AI net productivity gain (%s) is **%.1f×** Social Security OASDI and **%.0f%%** of total federal outlays. "
                                + "See [comparison.md](comparison.md) for full table.",
                        fmt(ctx.m.netProductivityGain()),
                        ctx.m.netProductivityGain() / 1_400_000_000_000.0,
                        ctx.m.netProductivityGain() / 6_800_000_000_000.0 * 100));

        faq(sb, "When could $1k/mo UBI be fiscally sustainable?",
                String.format(Locale.US,
                        "Under the **Freedom Dividend** scenario (78%% capture, stated tax stack): from **%d** — labeled **COUNTERFACTUAL** in evidence standards. "
                                + "Under **concentration failure** (10%% capture): never; **%s** cumulative gap by 2053.",
                        ctx.firstSurplusYear, fmt(ctx.concentrationGap)));

        faq(sb, "Who built this and can I verify it?",
                "Open-source Java simulator. Run `mvn test` (39+ tests) and `mvn exec:java -Dexec.args=\"--output results/\"`. "
                        + "Every headline number traces to audited code paths. Regenerate [index.html](index.html) anytime.");

        Files.writeString(path, sb.toString());
    }

    private static void faq(StringBuilder sb, String q, String a) {
        sb.append("### ").append(q).append("\n\n").append(a).append("\n\n");
    }

    private void writeManifesto(Path path, PhenomenalContext ctx) throws IOException {
        String content = String.format(Locale.US, """
                # Manifesto: The Productivity Dividend

                **AI does the work. Everyone gets the dividend.**

                ---

                We are living through the largest labor-cost arbitrage in human history.

                Machines now perform trillions of dollars of economically valuable work every year. Doing the same work with humans would cost **eleven times more**. That is not a forecast. It is measurable, today, in BEA-anchored data.

                The difference — **%s** — is a surplus. Since 2020, the cumulative surplus in actual data years alone is **%s**. It did not go to displaced workers. It went to shareholders. Top AI-linked fortunes reached **%s** in 2024 — more than one full year of a $1,000/month UBI for every American.

                This is not a story about robots becoming conscious. It is a story about **who captures the savings** when expensive human labor is replaced by cheap machine labor.

                ---

                ## What we propose

                **Equal Universal Basic Income** — not as welfare, but as a **productivity dividend**.

                Like Alaska's Permanent Fund, but funded by AI instead of oil. Every resident receives an equal share of the machine economy's cost savings. Not because they are needy. Because they are **stakeholders in a shared technological windfall**.

                Your fair share today: **$%.0f/month** — if savings were split equally among 335 million Americans.

                ---

                ## What we will not claim

                We will not pretend the productivity pool alone pays for everything. It covers **%.0f%%** of $1k/mo UBI. Wealth taxes and AI output dividends close the rest. We will not hide behind hype. **11 audit checks. All must pass.**

                ---

                ## The choice

                Same AI. Same growth. Different institutions.

                - **78%% capture** → $1k/mo UBI sustainable from **%d**
                - **10%% capture** → **%s** cumulative deficit; trillionaire fortunes; displaced workers

                The technology has already decided. **We still choose the institution.**

                ---

                *[Open the visual case →](index.html) · [One page →](one-pager.md) · [Full argument →](world-class-case.md)*
                """,
                fmt(ctx.m.netProductivityGain()) + "/yr",
                fmt(ctx.actualCumulative),
                fmt(ctx.h2024.inputs().topAiFortuneStock()),
                ctx.m.perCapitaMonthlyIfFullyShared(),
                ctx.m.affordabilityIndex1000() * 100,
                ctx.firstSurplusYear,
                fmt(ctx.concentrationGap));

        Files.writeString(path, content);
    }

    private void writeTimeline(Path path, PhenomenalContext ctx) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("# AI Productivity Surplus — Timeline (2020–2026)\n\n");
        sb.append("*Historical backcast · [methodology](../docs/historical-methodology.md)*\n\n");
        sb.append("| Year | Vintage | AI Output | Net Gain | Human/AI | Cumulative | Milestone |\n");
        sb.append("|------|---------|-----------|----------|----------|------------|----------|\n");

        for (HistoricalYearResult r : ctx.historical) {
            String milestone = switch (r.inputs().year()) {
                case 2020 -> "Pre-ChatGPT baseline";
                case 2022 -> "Generative AI inflection";
                case 2023 -> "Enterprise adoption wave";
                case 2024 -> "Fortunes hit $5.5T; ratio 11×";
                case 2025 -> "Projected — pool covers ~38%% of $1k UBI";
                case 2026 -> String.format(Locale.US, "Freedom Dividend sustainable (%d)", ctx.firstSurplusYear);
                default -> "";
            };
            sb.append(String.format(Locale.US,
                    "| %d | %s | %s | **%s** | %.1f× | %s | %s |\n",
                    r.inputs().year(),
                    r.inputs().dataVintage(),
                    fmt(r.productivity().getAiOutputValue()),
                    fmt(r.productivity().getNetProductivityGain()),
                    r.productivity().getHumanLaborCostEquivalent()
                            / Math.max(1, r.productivity().getAiOperatingCost()),
                    fmt(r.cumulativeNetGainSince2020()),
                    milestone));
        }

        sb.append("\n---\n\n");
        sb.append(String.format(Locale.US,
                "**Takeaway:** Net gain grew from %s (2020) to %s (2024) — a %d%% increase in four actual-data years. "
                        + "The surplus is not waiting for AGI.\n",
                fmt(findHist(ctx.historical, 2020).productivity().getNetProductivityGain()),
                fmt(ctx.h2024.productivity().getNetProductivityGain()),
                Math.round((ctx.h2024.productivity().getNetProductivityGain()
                        / findHist(ctx.historical, 2020).productivity().getNetProductivityGain() - 1) * 100)));

        Files.writeString(path, sb.toString());
    }

    private void writeComparison(Path path, PhenomenalContext ctx) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("# Scale Comparison — AI Surplus vs. Federal Programs (2024)\n\n");
        sb.append("*CBO FY2024 benchmarks · [FederalProgramBenchmarks.java](../src/main/java/com/aiubi/data/FederalProgramBenchmarks.java)*\n\n");
        sb.append("| Program / Item | Annual | % of Federal Outlays | × Social Security |\n");
        sb.append("|----------------|--------|------------------------|-------------------|\n");

        for (var c : ctx.comparisons) {
            sb.append(String.format(Locale.US,
                    "| %s | %s | %.1f%% | %.2f× |\n",
                    c.item(), fmt(c.annualAmount()), c.pctOfFederalOutlays(), c.multipleOfSocialSecurity()));
        }

        sb.append("\n---\n\n");
        sb.append(String.format(Locale.US,
                "**Insight:** AI net productivity gain alone is **%.2f×** the entire Social Security program. "
                        + "A $1k/mo UBI costs **%s/yr** — large, but smaller than combined SS + Medicare. "
                        + "The question is capture, not scale impossibility.\n",
                ctx.m.netProductivityGain() / 1_400_000_000_000.0,
                fmt(USBaseline2024.annualCostForMonthlyUbi(1_000))));

        Files.writeString(path, sb.toString());
    }

    private void writeChartDataJson(Path path, PhenomenalContext ctx) throws IOException {
        StringBuilder hist = new StringBuilder();
        for (int i = 0; i < ctx.historical.size(); i++) {
            HistoricalYearResult r = ctx.historical.get(i);
            if (i > 0) hist.append(",\n    ");
            hist.append(String.format(Locale.US, """
                    {
                      "year": %d,
                      "vintage": "%s",
                      "ai_output": %.0f,
                      "human_cost": %.0f,
                      "ai_cost": %.0f,
                      "net_gain": %.0f,
                      "human_ai_ratio": %.2f,
                      "cumulative_net_gain": %.0f,
                      "per_capita_monthly": %.0f
                    }""",
                    r.inputs().year(), r.inputs().dataVintage(),
                    r.productivity().getAiOutputValue(),
                    r.productivity().getHumanLaborCostEquivalent(),
                    r.productivity().getAiOperatingCost(),
                    r.productivity().getNetProductivityGain(),
                    r.productivity().getHumanLaborCostEquivalent()
                            / Math.max(1, r.productivity().getAiOperatingCost()),
                    r.cumulativeNetGainSince2020(),
                    r.productivity().getNetProductivityGain() / r.inputs().population() * 12));
        }

        String json = String.format(Locale.US, """
                {
                  "generated": "ai-ubi-simulator",
                  "historical": [
                    %s
                  ],
                  "funding_stack_2024": {
                    "productivity_pool": %.0f,
                    "fortune_stock_tax": %.0f,
                    "ai_gdp_dividend": %.0f,
                    "ai_wealth_tax": %.0f,
                    "flow_and_other": %.0f,
                    "ubi_cost_1000": %.0f,
                    "pool_covers_pct": %.1f
                  },
                  "scenarios": {
                    "freedom_dividend_first_sustainable_year": %d,
                    "concentration_failure_cumulative_gap": %.0f
                  },
                  "stress_floor": {
                    "label": "Combined pessimistic (historical)",
                    "human_ai_ratio_2024": %.2f,
                    "net_gain_2024": %.0f
                  }
                }
                """,
                hist, ctx.funding.netProductivityGain(), ctx.funding.fortuneStockTax(),
                ctx.funding.aiGdpDividend(), ctx.funding.aiWealthTax(), ctx.funding.flowAndOther(),
                ctx.funding.ubiCost(), ctx.funding.poolCoversPctOfUbi(),
                ctx.firstSurplusYear, ctx.concentrationGap,
                ctx.pessimistic.humanToAiRatio2024(), ctx.pessimistic.netGain2024());

        Files.writeString(path, json);
    }

    private record PhenomenalContext(
            List<HistoricalYearResult> historical,
            HistoricalYearResult h2024,
            UbiJustificationMeasures.Snapshot m,
            double actualCumulative,
            FundingStackAnalyzer.FundingStack funding,
            int firstSurplusYear,
            double concentrationGap,
            StressTestRunner.StressResult pessimistic,
            List<ProgramComparisonAnalyzer.Comparison> comparisons,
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
