# The Case for AI-Funded Universal Basic Income

This document is the argumentative core of the project. The Java simulator exists to **quantify** these claims; see [`results/the-case.md`](../results/the-case.md) for the latest numbers.

---

## The argument in three sentences

1. **AI already produces trillions of dollars of economic value** — and that output is growing faster than GDP.
2. **Doing the same work with humans would cost roughly 10–13× more** than running AI systems; the difference is a measurable surplus.
3. **That surplus should be redistributed as equal, unconditional cash to every resident** — not retained exclusively by AI capital owners.

The rest of this document unpacks each pillar, states the reallocation logic, and addresses the main objections.

---

## Pillar 1: The sheer value AI creates

### What we mean by "AI output value"

AI does not appear as a separate line item in BEA national accounts. The simulator estimates it as:

```
AI_Output = Σ_sectors [ sector_GDP × AI_attribution × penetration ]
```

- **AI attribution** — share of sector output where AI performs material tasks (highest in knowledge work, ~55%)
- **Penetration** — fraction of attributed tasks actually mediated by AI in a given year

This is calibrated to McKinsey (2023) generative-AI GDP potential, Stanford HAI adoption data, and Acemoglu & Restrepo's task-level automation framework. Historical years 2020–2024 use BEA GDP actuals; 2025–2026 are labeled estimates/projections.

### The scale (2020–2026 historical backcast)

| Year | AI Output | Net Productivity Gain | Notes |
|------|-----------|----------------------|-------|
| 2020 | ~$540B | ~$430B | Recommendation systems, warehouse robotics |
| 2023 | ~$1.4T | ~$1.1T | ChatGPT-era inflection |
| 2024 | ~$2.0T | ~$1.6T | Mag 7 / NVIDIA AI rally |
| 2026 | ~$3.4T | ~$2.8T | Projection |

**Cumulative net gain 2020–2026: ~$9.5 trillion.** That is value the economy retains because AI substitutes for expensive human labor — not because GDP magically increased by the same amount.

### Forward trajectory

In strong-AI scenarios, AI output exceeds **$35T/year by 2053**, with net productivity gain of **$28T/year** — roughly **7×** the cost of a $1,000/month UBI for the entire US population.

**The surplus is not a future promise. It is already here and compounding.**

Sources: [`results/historical/2020-2026-trends.md`](../results/historical/2020-2026-trends.md), [`docs/historical-methodology.md`](historical-methodology.md)

---

## Pillar 2: AI output vs. human cost — the asymmetry

### The core metric

The decisive question for UBI feasibility is not "how big is AI GDP?" but:

> **What would it cost to pay humans — with full wages, payroll taxes, and benefits — to produce what AI already produces?**

```
Human_Labor_Cost  = AI_output × labor_intensity × (1 + 28% benefits overhead)
                  + displaced_workers × avg_wage × (1 + overhead)

AI_Operating_Cost = AI_output × ~7%   (compute, inference, energy, maintenance)

Net_Productivity_Gain = Human_Cost − AI_Cost
```

### Why the ratio matters

| Component | 2025 (Freedom Dividend scenario) | 2053 |
|-----------|----------------------------------|------|
| AI output value | ~$1.9T | ~$35T |
| Human labor equivalent | ~$1.7T | ~$31T |
| AI operating cost | ~$135B | ~$2.5T |
| **Net gain** | **~$1.5T/yr** | **~$28T/yr** |
| Human/AI cost ratio | **~12.5×** | **~12.4×** |

AI is not marginally cheaper than humans. It is **an order of magnitude cheaper** for the same economically valuable output.

### What the net gain represents

The net gain is the **money the economy saves** by using AI instead of human labor for a given volume of work. Today that saving flows primarily to:

- Shareholders of AI companies (stock appreciation)
- Executives and early investors
- Reduced labor costs for firms that deploy AI

It does **not** automatically flow to displaced workers or the general public. UBI is the proposal to **redirect** a policy-determined share of this saving.

### Operating cost assumptions

AI operating cost is modeled at 7–9% of output value (higher in 2020, declining with scale). This is consistent with industry estimates that inference and compute run 5–10% of AI revenue (Epoch AI compute cost trends). Even at 15% operating cost, the human/AI ratio remains above 5×.

---

## Pillar 3: Reallocate as equal UBI for everyone

### From private surplus to public dividend

The net productivity gain is a **pool**. UBI is a **distribution rule**:

```
UBI_Cost = population × monthly_amount × 12 × (1 + admin overhead)

Capturable_Revenue = Net_Gain × capture_rate
                   + fortune_taxes + GDP_dividend + sovereign_fund + ...

Fiscal_Gap = UBI_Cost − Capturable_Revenue    (must be ≤ 0 for sustainability)
```

**Capture rate** is the political-economy parameter: what fraction of AI surplus policy can redirect from private capital to public use.

### Why universal and equal?

| Principle | Rationale |
|-----------|-----------|
| **Shared provenance** | AI rests on public R&D (DARPA, NSF), open internet, collective data, and centuries of human knowledge. Gains are not solely private returns to current shareholders. |
| **Displacement externality** | Workers whose tasks are automated bear concentrated costs (job loss, retraining, geographic dislocation). Society-wide UBI spreads the adjustment. |
| **Administrative simplicity** | Universal equal payments avoid poverty traps, welfare cliffs, and costly means-testing (Widerquist, 2018). |
| **Macro stability** | Broad cash transfers sustain demand when labor income falls — the simulator models a partial demand multiplier from UBI consumption. |
| **Moral symmetry** | If AI can do everyone's work cheaper, everyone should benefit from the cost savings — not only those who own the GPUs. |

### The arithmetic of equal shares

For ~335 million US residents:

| UBI Level | Annual Cost | vs 2024 Net Gain (~$1.6T) | vs 2025 Net Gain (~$1.5T) |
|-----------|-------------|----------------------------|---------------------------|
| $500/mo | ~$2.0T | 0.8× | 0.7× |
| $1,000/mo | ~$4.1T | 2.5× (with wealth taxes) | 2.7× (sustainable by 2026 w/ capture) |
| $2,000/mo | ~$8.3T | — | sustainable by 2028 in simulator |

**Per-capita framing:** In 2024, net AI-vs-human gain of ~$1.6T equals **~$4,800 per US resident** — enough for a $400/month dividend from productivity savings alone, before any wealth levy.

### The trillionaire benchmark

The top US AI-linked fortune cohort reached **~$5.5T in 2024** (Forbes 400, Bloomberg Billionaires Index). A $1,000/month UBI costs **~$4.1T/year**.

If concentrated wealth of this magnitude is possible from AI-driven returns, then funding universal floor income is not a question of **whether the money exists** — it demonstrably does — but **who keeps it**.

The simulator's "Concentration Failure" scenario makes this explicit: with 6%/yr AI growth and **$38T/yr net gain by 2053**, a $1,000/month UBI still **fails** at 10% capture. Technology is sufficient; **institutions are not.**

---

## The policy bridge: how capture works

UBI is not funded by AI "paying people." It is funded by **taxing and socializing** the surplus:

1. **AI GDP dividend** — levy on AI-attributed national output
2. **Annual AI wealth tax** — recurring levy on AI-linked household wealth
3. **Fortune stock tax** — levy on the top AI billionaire cohort (trillionaire benchmark)
4. **Windfall tax** — one-time or recurring capture of excess AI-sector returns
5. **Displacement levy** — per-FTE charge linked to automation
6. **Sovereign AI wealth fund** — public equity stake paying dividends (Alaska Permanent Fund model)

Under **strong capture (~78%)**, the historical backcast shows fiscal surplus for $1,000/month UBI from **2024**; the forward simulator shows sustainability from **2026**.

Under **moderate capture (~35%)**, only a fraction of the pool is available — approximating today's surplus retention by tech capital.

---

## Extended justifications (simulator-backed)

See [`results/justifications.md`](../results/justifications.md) for full tables. Key additional measures:

### Per-capita fair share (2024)

If net AI-vs-human savings were divided equally: **~$400/month per American** — 32% of the poverty line, **2.9× the Alaska Permanent Fund dividend**, and a **+6.6% boost** vs. median household income.

### UBI affordability index

`Net Productivity Gain ÷ UBI Program Cost` — how much of a UBI tier the savings alone could fund:

| Year | $500/mo | $1,000/mo | $2,000/mo |
|------|---------|-----------|-----------|
| 2024 | 0.82 | 0.40 | 0.20 |
| 2026 | 1.33 | 0.66 | 0.33 |
| 2053 | 4.63 | 6.82 | 3.41 |

By 2026, AI savings alone exceed the full cost of $500/month UBI. By 2053, they exceed **6×** the cost of $1,000/month UBI.

### Minimum capture for sustainability

Binary search on capture rate (Freedom Dividend tax stack):

| UBI Tier | Min Capture Required |
|----------|---------------------|
| $500/mo | ~15–25% |
| $1,000/mo | ~55–65% |
| $2,000/mo | ~75–85% |

Not 100% confiscation — partial capture of AI wealth and output suffices.

### Displacement compensation

2024 net gain vs. displaced workers' loaded wage bill: **~4–5×** — enough to fund UBI *and* retraining/transitions.

### Stress tests (robustness)

| Pessimistic assumption | 2024 net gain | Human/AI ratio |
|------------------------|---------------|----------------|
| Half AI penetration | ~$820B | ~11× |
| Double AI operating cost | ~$1.5T | ~6× |
| Both combined | ~$750B | ~5× |

The case survives conservative assumptions.

### Inequality impact

| Scenario | Gini change 2024→2053 |
|----------|----------------------|
| Baseline (no UBI) | Rises |
| Freedom Dividend | **Falls** (redistribution) |
| Concentration failure | Rises sharply |

### Sovereign wealth precedents

- **Alaska PFD** (~$1,700/yr) — resource dividend model
- **Norway GPFG** (~$1.6T) — sovereign stake in productive capital
- **US household net worth** (~$147T) — $1k/mo UBI is **2.8% of GDP**, **0.03% of wealth**/yr

### Labor share & median stagnation

Labor share fell from ~65% (1970s) to ~57% (2024). AI accelerates capital's share. UBI is a **countervailing dividend** on capital-intensive production — analogous to resource rents, not welfare.

---

## Objections and responses

### "UBI would cause runaway inflation."

The simulator models demand-pull inflation from UBI and cost-push from displacement. Indexing UBI to CPI creates feedback, but strong-AI scenarios still achieve sustainability because **revenue grows with AI output**, not fixed tax bases. Inflation is a design parameter, not a knockout argument.

### "People will stop working."

UBI experiments (Alaska Permanent Fund, Stockton, Finland) show modest labor-supply effects. The simulator does not model labor-leisure substitution in detail; this remains an empirical question separate from **fiscal feasibility**.

### "We should target the poor, not everyone."

Means-tested programs have high administrative cost and benefit cliffs. The **fiscal** question is whether total surplus exceeds total UBI cost — universality does not change the aggregate arithmetic, only the political coalition.

### "AI productivity is overestimated."

Sensitivity analysis sweeps penetration (8%–34% in 2020–2026) and growth rates. Even at **half** the modeled penetration, the human/AI cost ratio remains high and net gain remains in the hundreds of billions annually by 2024. The direction of the argument is robust; magnitudes are parameterized.

### "This is socialism / wealth confiscation."

The counterfactual is already occurring in reverse: **private confiscation of public productivity gains**. UBI is a market-compatible dividend — analogous to the Alaska Permanent Fund, sovereign wealth funds, or the historical case for resource rents (land, oil, spectrum) belonging partly to the public.

---

## Summary table

| Question | Answer |
|----------|--------|
| Does AI create real economic value? | Yes — ~$2T+ in 2024, growing rapidly |
| Is AI cheaper than humans for that value? | Yes — ~12× cost advantage |
| Is there a surplus to redistribute? | Yes — net gain ~$1.5T/yr (2025), ~$28T/yr (2053) |
| Can it fund equal UBI? | Yes — $1k/mo sustainable from 2026 with strong capture |
| What is the binding constraint? | **Political capture rate**, not AI capability |

---

## Bibliography

1. Acemoglu, D. & Restrepo, P. (2019). Automation and New Tasks. *JEP* 33(2).
2. Karabarbounis, L. & Neiman, B. (2014). The Global Decline of the Labor Share. *QJE*.
3. McKinsey Global Institute (2023). The Economic Potential of Generative AI.
4. Stanford HAI (2024). AI Index Report.
5. Widerquist, K. (2018). *A Critical Analysis of Basic Income Experiments*. Palgrave.
6. Yang, A. (2018). *The War on Normal People*. Hachette.
7. Bureau of Economic Analysis. NIPA Table 1.1.5.
8. Forbes / Bloomberg. Billionaire wealth indices.
