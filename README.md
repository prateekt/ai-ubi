# AI-Funded Universal Basic Income

### AI does $2 trillion of work per year. Humans would cost 11× more. That $1.6 trillion gap belongs to everyone.

A **rigorous, audited** case for equal UBI — built on BEA data, a Java macro simulator, and 11 automated consistency checks.

| | |
|:--|:--|
| **$1.64T/yr** | Net AI-vs-human savings (2024, audited) |
| **11.3×** | Human cost for the same work (6× under worst stress) |
| **$409/mo** | Per-person fair share if savings were split equally |
| **$4.59T** | Cumulative surplus, 2020–2024 actual years |
| **11/11** | Internal audit checks passed |

**→ [Complete brief](results/brief.html)** · [Dashboard](results/index.html) · [Executive summary](results/executive-summary.md) · [Slides](results/slides.md) · [START HERE](results/START-HERE.md) · [Share kit](results/share.md) · [Audit](results/audit.md)

---

## The Case in Three Pillars

### 1. AI creates extraordinary value

AI-mediated output is already a multi-trillion-dollar slice of the US economy — growing **525% from 2020 to 2026** in our historical backcast. By 2053, AI output exceeds **$35T/year** in strong-growth scenarios. This is not future hype; BEA GDP, Stanford HAI adoption data, and Forbes/Bloomberg fortune trajectories anchor the estimates.

### 2. AI is an order of magnitude cheaper than humans

For the same economically valuable work, humans would cost **~10–13× more** than AI systems (loaded wages + benefits vs. ~7% operating cost). The **net productivity gain** — human cost minus AI cost — is the UBI pool:

| Year | AI Output | Human Cost | AI Cost | **Net Gain** | Human/AI |
|------|-----------|------------|---------|------------|----------|
| 2024 | $2.04T | $1.80T | $159B | **$1.64T** | 11.3× |
| 2025 | $1.93T | $1.69T | $135B | **$1.55T** | 12.5× |
| 2053 | $35.4T | $30.7T | $2.48T | **$28.2T** | 12.4× |

In 2025, net gain alone covers **~38%** of a $1,000/month UBI before any wealth taxes.

### 3. Reallocate the surplus as equal UBI for everyone

The money exists. Top AI-linked fortunes reached **$5.5T in 2024** — more than one year's $1,000/month UBI (~$4.1T). The binding constraint is **who captures the surplus**, not whether AI can fund it:

- **Strong capture (78%)** → $1,000/mo UBI sustainable from **2026**; $2,000/mo from **2028**
- **Concentration failure (10% capture)** → same AI growth, **$118T cumulative deficit** despite $38T/yr net gain by 2053

Equal, universal UBI is the institutional mechanism to return AI's cost savings to **every resident** — not only shareholders. See [the full argument](docs/the-case-for-ai-ubi.md).

## Core Question

> If AI performs an increasing share of economically valuable work at a fraction of human cost, can that surplus be redistributed as equal UBI for the entire US population?

The answer depends not on AI capability alone, but on **who captures the surplus** and **which policy mechanisms** convert private gains into public revenue.

## Theory

### Funding Mechanisms

UBI is not funded by AI "paying people directly." It is funded by **redistributing AI-captured surplus** through explicit policy levers:

| Mechanism | Description | Simulator Parameter |
|-----------|-------------|---------------------|
| AI productivity dividend tax | Tax on marginal output attributable to AI/automation | `aiSurplusTaxRate` |
| Automation displacement levy | Tax tied to displaced FTEs | `displacementLevyRate` |
| Sovereign AI wealth fund | Public equity stake in AI infrastructure | `publicOwnershipShare`, `fundDividendRate` |
| Windfall profit capture | Tax on excess AI-sector returns | `windfallTaxRate` |
| Broad-base backstop | VAT/consumption tax to cover shortfalls | `backstopTaxRate` |
| AI wealth levy | Annual tax on AI-attributed household wealth | `annualAiWealthTaxRate` |
| Billionaire stock tax | Annual levy on top AI fortune cohort (trillionaire benchmark) | `topFortuneStockTaxRate` |

### The Trillionaire Benchmark

Higher UBI tiers remain small relative to concentrated AI wealth and national household net worth (~$147T):

| UBI Level | Monthly | Annual Cost | vs Top AI Fortunes (~$5.5T) | vs US Household Wealth |
|-----------|---------|-------------|-------------------------------|------------------------|
| Floor | $500/mo | ~$2.0T/yr | 36% of fortune cohort | 1.4% |
| Freedom Dividend | $1,000/mo | ~$4.1T/yr | 75% of fortune cohort | 2.8% |
| Poverty-line | $1,255/mo | ~$5.2T/yr | 95% of fortune cohort | 3.5% |
| Living Wage | $2,000/mo | ~$8.3T/yr | 1.5× fortune cohort | 5.6% |
| High | $3,000/mo | ~$12.4T/yr | 2.3× fortune cohort | 8.4% |

If individual fortunes can reach **trillionaire scale**, funding $1,000–$2,000/month UBI is a question of **political capture**, not whether the surplus exists.

### Sustainability Constraint

Each simulation year `t` tracks:

```
UBI_Cost(t) = eligible_population(t) × ubi_annual(t) × (1 + admin_overhead)

Capturable_Revenue(t) = Σ_sectors [ AI_surplus(t,s) × capture_rate(t) ]
                      + sovereign_fund_dividends(t)
                      + backstop_taxes(t)

Fiscal_Gap(t) = UBI_Cost(t) - Capturable_Revenue(t)
```

**Sustainability** means `Fiscal_Gap(t) ≤ 0` for all years in the simulation horizon (30 years by default).

### US Baseline (2024)

| Constant | Value | Source |
|----------|-------|--------|
| Population | ~335M | US Census Bureau |
| Nominal GDP | ~$28.8T | BEA |
| Federal receipts | ~$4.9T | CBO / Treasury |
| Poverty threshold | ~$15k/yr | HHS |
| Labor share of income | ~57% | BLS / Karabarbounis-Neiman |

See [docs/theory.md](docs/theory.md) for the full theoretical framework, equations, and bibliography.

### AI Productivity vs Human Cost

The simulator tracks a core metric: **what AI produces vs what humans would cost** for the same work.

```
Net Productivity Gain = Human Labor Cost Equivalent − AI Operating Cost
```

This is the economic surplus available for reallocation as AI UBI. See [`results/productivity-summary.md`](results/productivity-summary.md) for cross-scenario comparisons and [`results/revenue-summary.md`](results/revenue-summary.md) for revenue channel breakdowns.

### Historical Trends (2020–2026)

Year-by-year backcast with cited BEA GDP, Census population, Forbes/Bloomberg fortunes, and Stanford/McKinsey AI penetration estimates. Methodology: [`docs/historical-methodology.md`](docs/historical-methodology.md).

```bash
mvn exec:java -Dexec.args="--historical --output results/"
```

See [`results/historical/2020-2026-trends.md`](results/historical/2020-2026-trends.md).

## Model

The simulator is a **discrete-time, stock-flow-consistent lite** macro model with five economic sectors:

1. **Agriculture** (1% of GDP)
2. **Manufacturing** (11%)
3. **Services** (45%)
4. **Knowledge work** (28%)
5. **Public sector** (15%)

Each year, the model applies:

1. AI productivity shocks and automation displacement per sector
2. Labor market feedback (unemployment, wage pressure, declining labor share)
3. AI surplus computation and revenue capture via tax policy
4. UBI outlays with optional inflation indexing
5. Inflation dynamics (demand-pull from UBI + supply shock from displacement)
6. Gini coefficient proxy and public debt accumulation

### Scenarios

| Scenario | UBI/mo | AI Growth | Capture | Purpose |
|----------|--------|-----------|---------|---------|
| Baseline | $0 | Moderate | Low | Counterfactual without UBI |
| Modest UBI | $500 | Moderate | Medium | Floor comparison |
| Freedom Dividend | $1,000 | High | Strong | Yang-scale ($12k/yr) |
| Poverty-line UBI | $1,255 | High | Strong | HHS poverty guideline |
| Sovereign Fund | $1,000 | High | Public ownership 35% | Alaska Permanent Fund analog |
| Living Wage UBI | $2,000 | High | Very strong | $24k/yr living standard |
| Concentration Failure | $1,000 | High | Low (10%) | Capital captures surplus |

### Limitations

- Does not predict AI capability trajectories; uses parameterized productivity scenarios
- No household-level microsimulation or regional breakdown
- Political feasibility encoded only via capture-rate parameters
- Inflation and labor market models are simplified (Phillips-curve-lite)

## Results

<!-- RESULTS:START -->

# Scenario Summary

| Scenario | UBI/mo | UBI/yr | Sustainable | First Sustainable Year | Cumulative Gap | Final GDP | Trillionaire Eq. | Debt/GDP |
|----------|--------|--------|-------------|------------------------|----------------|-----------|------------------|----------|
| Baseline | $0 | $0 | Yes | N/A | $0 | $50.92T | 13.7 | 54.8% |
| Concentration Failure | $1,000 | $12,000 | No | N/A | $118.45T | $191.78T | 44.1 | 76.3% |
| Freedom Dividend | $1,000 | $12,000 | Yes | 2026 | $24.96B | $145.48T | 36.4 | 19.2% |
| Living Wage UBI | $2,000 | $24,000 | Yes | 2028 | $2.40T | $220.57T | 45.5 | 13.7% |
| Modest UBI | $500 | $6,000 | Yes | 2026 | $22.55B | $102.03T | 26.2 | 27.4% |
| Poverty-line UBI | $1,255 | $15,060 | Yes | 2027 | $1.21T | $145.48T | 36.4 | 20.0% |
| Sovereign Fund | $1,000 | $12,000 | Yes | 2027 | $524.81B | $210.53T | 45.1 | 13.5% |

<!-- RESULTS:END -->

### Key Findings

1. **AI vs humans: ~12× cost advantage** — AI delivers ~$1.9T of value for ~$135B in operating costs; humans would cost ~$1.7T for the same work. **Net productivity gain: ~$1.5T/yr** (2025).
2. **The surplus is already trillions** — Cumulative net gain 2020–2026: **$9.5T** (historical backcast). By 2053: **$28T/yr**.
3. **Equal UBI is affordable with capture** — $1,000/month sustainable from 2026; $2,000/month from 2028. Revenue reaches **$40T/yr** by 2053.
4. **Capture is the lever** — Concentration failure ($1k/mo at 10% capture) fails despite $38T/yr productivity gain. Technology is sufficient; institutions are not.
5. **Per-capita fair share: ~$400/mo** (2024) — 2.9× Alaska PFD; displacement compensation ratio **4–5×**
6. **Stress-tested** — Half penetration + double AI cost still yields **~$750B/yr** net gain and **5×** human/AI ratio
7. **Read the case** — [World-class case](docs/world-class-case.md) · [Live brief](results/world-class-case.md) · [Justifications](results/justifications.md)

## Run Instructions

### Prerequisites

- Java 21+
- Maven 3.8+

### Build and test

```bash
mvn test
```

### Run all scenarios and sensitivity analysis

```bash
mvn exec:java -Dexec.args="--run-all --sensitivity --historical --justifications --output results/"
```

Results are written to `results/`:

**Start here**
- `results/brief.html` — **complete brief**: self-contained, print-ready, best link to share (works offline)
- `results/index.html` — **interactive dashboard**: charts, funding stack, FAQ, visual case
- `results/executive-summary.md` — 3-minute policy brief for decision-makers
- `results/slides.md` — 10-slide deck with speaker notes
- `results/share.md` — tweet thread, email subjects, copy-paste pitch
- `results/START-HERE.md` — **entry point**: hero stats, paths for every audience, story diagram
- `results/manifesto.md` — punchy 60-second manifesto
- `results/faq.md` — objections answered honestly
- `results/timeline.md` — year-by-year surplus narrative (2020–2026)
- `results/comparison.md` — AI surplus vs. federal programs
- `results/chart-data.json` — chart-ready time series + funding stack
- `results/one-pager.md` — single-page executive summary
- `results/pitch.md` — 30 sec / 2 min / 10 min pitch scripts
- `results/headlines.json` — slide-ready hero stats and taglines

**Evidence**
- `results/audit.md` — 11 automated consistency checks (must all PASS)
- `results/world-class-case.md` — flagship brief: rock-solid case, funding stack, prebuttals
- `results/the-case.md` — three-pillar evidence brief
- `results/justifications.md` — extended stats, affordability indices, stress tests, capture thresholds
- `results/justification-measures.csv` — per-year justification metrics (chart-ready)
- `results/stress-tests.csv` — pessimistic scenario results
- `results/summary.md` — cross-scenario comparison
- `results/revenue-summary.md` — revenue by channel (GDP dividend, wealth tax, fortune taxes, etc.)
- `results/productivity-summary.md` — AI output vs human labor cost vs net gain
- `results/scenarios/*.md` — year-by-year time series per scenario
- `results/scenarios/*-revenue.md` — per-scenario revenue channel breakdown
- `results/historical/2020-2026-trends.md` — cited year-by-year backcast (2020–2026)
- `results/historical/2020-2026-trends.csv` — chart-ready historical data
- `results/historical/2020-2026-sources.md` — per-year data sources
- `results/sensitivity/capture_vs_ubi.md` — sensitivity matrix
- `results/sensitivity/grid.csv` — chart-ready data

## Project Structure

```
ai-ubi/
├── pom.xml
├── README.md
├── docs/
│   ├── theory.md
│   ├── the-case-for-ai-ubi.md   # Full argumentative case
│   ├── world-class-case.md      # Flagship manifesto
│   ├── evidence-standards.md    # Epistemic classification & audit rules
│   └── historical-methodology.md
├── scenarios/           # JSON scenario definitions
├── src/main/java/       # Simulator source
├── src/test/java/       # Unit tests
└── results/             # Generated output
```

## References

- Acemoglu, D. & Restrepo, P. (2019). Automation and New Tasks. *Journal of Economic Perspectives*.
- Karabarbounis, L. & Neiman, B. (2014). The Global Decline of the Labor Share. *Quarterly Journal of Economics*.
- Widerquist, K. (2018). *A Critical Analysis of Basic Income Experiments*. Palgrave Macmillan.
- Yang, A. (2018). *The War on Normal People*. Hachette Books.
- McKinsey Global Institute (2023). The Economic Potential of Generative AI.
- Congressional Budget Office (2024). Budget and Economic Outlook.
- Alaska Permanent Fund Corporation — model for sovereign wealth fund scenarios.

## License

MIT
