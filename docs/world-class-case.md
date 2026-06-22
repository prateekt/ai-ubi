# The World-Class Case for AI-Funded Universal Basic Income

*A rigorous, evidence-backed argument that AI productivity surplus can and should fund equal Universal Basic Income for every resident. This document is the static companion to the live simulator output at [`results/world-class-case.md`](../results/world-class-case.md).*

**Before citing any number externally:** run `mvn test` and verify [`results/audit.md`](../results/audit.md) shows **11/11 PASS**. See [`evidence-standards.md`](evidence-standards.md).

---

## Why this matters now

We are living through the largest shift in the cost of economically valuable work since the Industrial Revolution. Artificial intelligence does not merely add to GDP — it performs an exploding share of knowledge, service, and production tasks at **roughly one-twelfth the loaded cost of human labor**.

That cost gap is not a forecast. By 2024 it was **$1.6 trillion per year** in the United States alone — calibrated to Bureau of Economic Analysis GDP, Census population, Stanford HAI adoption data, and Forbes/Bloomberg fortune trajectories.

The question is no longer *whether* AI creates enough value to fund a universal floor income. The question is **who captures that value** — everyone, or a handful of shareholders racing toward trillionaire fortunes.

---

## The argument (five propositions)

### 1. The surplus is real and measurable

We define **AI output value** as sector GDP × AI task attribution × penetration — the same framework used by McKinsey (2023), Stanford HAI (2024), and Acemoglu & Restrepo (2019). Historical years anchor to BEA actuals; projections are explicitly labeled.

**2024 actual:** ~$2.0T AI output, ~$1.6T net productivity gain (human cost minus AI operating cost).

### 2. The cost asymmetry is structural

Humans cost loaded wages + 28% benefits overhead. AI costs ~7% of output (compute, inference, energy). The **human/AI ratio holds at 10–13×** across 2020–2053 in every simulator scenario — including pessimistic stress tests (half penetration, double operating cost).

This is not a temporary arbitrage. It is the economics of infinitely scalable, near-zero-marginal-cost intelligence.

### 3. Equal UBI is the right distribution rule

| Principle | Why |
|-----------|-----|
| **Shared provenance** | AI rests on DARPA, NSF, the open internet, collective data, and centuries of human knowledge |
| **Displacement justice** | Workers bear concentrated adjustment costs; society-wide UBI is severance for all |
| **Administrative efficiency** | 3% overhead (simulator) vs. 15–30% for US means-tested programs (CBPP) |
| **Macro stability** | Broad cash transfers sustain demand as labor share falls (Karabarbounis-Neiman) |
| **Political durability** | Universality builds the coalition to capture AI wealth; means-testing fractures it |

### 4. The scale is affordable

| Benchmark | 2024 scale |
|-----------|------------|
| $1,000/mo UBI (335M people) | ~$4.1T/yr |
| 2024 net AI-vs-human gain | ~$1.6T/yr (40% of program cost) |
| Top AI-linked fortunes | ~$5.5T (1.3× one year's UBI) |
| vs. Social Security | UBI ≈ 3× SS; net gain ≈ 1.2× SS |
| vs. household net worth | $1k/mo UBI = 2.8% of annual GDP, 0.03% of $147T wealth |

### 5. Capture — not capability — is the binding constraint

The simulator's **Concentration Failure** scenario proves this: identical AI growth, $38T/yr net gain by 2053, but **$118T cumulative deficit** at 10% capture. The **Freedom Dividend** scenario: sustainable from **2026** at 78% capture.

Technology is sufficient. Institutions are not — yet.

---

## Evidence hierarchy

A world-class case rests on layered evidence, not a single model run:

| Layer | Source | What it shows |
|-------|--------|---------------|
| **L1: Actuals** | BEA GDP, Census pop, Forbes/Bloomberg fortunes (2020–2024) | Historical backcast: $9.5T cumulative net gain |
| **L2: Industry calibration** | McKinsey, Stanford HAI, Goldman Sachs, Epoch AI | Penetration and op-cost assumptions |
| **L3: Forward simulation** | 7 scenarios, 30-year horizon, stock-flow fiscal model | Sustainability, revenue channels, inequality |
| **L4: Stress tests** | Half penetration, double costs, low growth, low capture | Robustness of core ratios |
| **L5: Sensitivity grid** | 288 combinations (growth × capture × UBI) | Parameter space mapping |
| **L6: International precedents** | Alaska PFD, Norway GPFG, Kenya GiveDirectly, Finland | Institutional feasibility |

---

## International precedents (we are not first)

The US would not invent redistribution from productive capital:

- **Alaska Permanent Fund** — ~$1,700/yr per resident from oil rents. AI is the inexhaustible rent.
- **Norway GPFG** — ~$1.6T sovereign fund from resource wealth. AI infrastructure is the next asset class.
- **Kenya GiveDirectly** — 12-year RCT: consumption up, mental health up, business creation up, minimal labor withdrawal.
- **Finland basic income** — wellbeing gains, modest employment effects.
- **EU AI Act** — global race to govern AI value; the US can lead on *distribution*, not just regulation.

2024 US fair-share AI dividend: **~$409/month per person** — larger than Alaska PFD, GiveDirectly, and Iran's subsidy reform combined.

---

## Policy roadmap

### Phase 1 (2025–2027): Measure and begin capture
- AI GDP satellite account in BEA national accounts
- 15–25% AI productivity dividend on attributed output
- Sovereign AI Fund (10–15% public stake)
- State-level $500/mo pilots

### Phase 2 (2028–2031): National floor
- 50–65% capture via fortune stock tax + wealth windfall levy
- $1,000/mo national UBI (Freedom Dividend tier)
- CPI indexing; IRS negative-income-tax delivery

### Phase 3 (2032–2035): Living standard
- $1,500–2,000/mo as AI output exceeds $5T/yr
- Sovereign fund dividends as dominant revenue channel
- Displacement levy → retraining and regional adjustment

---

## What would falsify this case

Intellectual honesty requires stating what would prove us wrong:

1. AI operating costs converge to >50% of human labor (ratio → <2×)
2. AI-attributed output stagnates below $500B/yr through 2030
3. Capture rate remains <15% with no sovereign fund alternative
4. UBI causes sustained >10%/yr inflation without AI output growth
5. Knowledge-work AI penetration remains <5% through 2030

None of these conditions hold today.

---

## The closing argument

Every major economic transition — agriculture, industry, computation — eventually produced institutions to share the gains: labor law, social insurance, public education, the 40-hour week.

AI is the next transition. The surplus is already here — **$9.5 trillion cumulative since 2020**, compounding at 40%+ per year.

We can fund a **$1,000/month dividend for every American** from the difference between what AI produces and what humans would cost to produce the same.

Or we can watch that difference accumulate in a handful of accounts worth more than the entire annual output of most nations.

**The technology has decided. We still get to choose the institution.**

---

## Generate live numbers

```bash
mvn exec:java -Dexec.args="--run-all --historical --justifications --output results/"
```

| Output | Description |
|--------|-------------|
| [`results/world-class-case.md`](../results/world-class-case.md) | Live flagship brief |
| [`results/the-case.md`](../results/the-case.md) | Three-pillar evidence brief |
| [`results/justifications.md`](../results/justifications.md) | Extended stats & stress tests |
| [`results/historical/2020-2026-trends.md`](../results/historical/2020-2026-trends.md) | Cited year-by-year backcast |

## Bibliography

1. Acemoglu, D. & Restrepo, P. (2019). Automation and New Tasks. *JEP* 33(2).
2. Bureau of Economic Analysis. NIPA Table 1.1.5.
3. Congressional Budget Office. Budget and Economic Outlook (FY2024).
4. Karabarbounis, L. & Neiman, B. (2014). The Global Decline of the Labor Share. *QJE*.
5. McKinsey Global Institute (2023). The Economic Potential of Generative AI.
6. Stanford HAI (2024). AI Index Report.
7. Haushofer, J. & Shapiro, J. (2016). The Short-term Impact of Unconditional Cash Transfers. *QJE*.
8. Widerquist, K. (2018). *A Critical Analysis of Basic Income Experiments*. Palgrave.
9. Alaska Permanent Fund Corporation. Annual reports.
10. Norges Bank Investment Management. GPFG annual report.
