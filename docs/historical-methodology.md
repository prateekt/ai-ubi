# Historical Backcast Methodology (2020–2026)

This document describes how the simulator estimates **AI productivity surplus** and **capturable revenue** for each year from 2020 through 2026, using cited US macro data and the same equations as the forward projection model.

## 1. Purpose

The forward simulator begins in 2024. The historical backcast answers:

> How much economic value did AI produce each year (2020–2026), what would it have cost humans to do the same work, and how much could have been captured for AI UBI?

## 2. Data Sources

### 2.1 Nominal GDP (2020–2024 actual)

| Year | GDP ($ billions) | Source |
|------|------------------|--------|
| 2020 | 21,060.5 | BEA NIPA Table 1.1.5 |
| 2021 | 23,315.1 | BEA NIPA Table 1.1.5 |
| 2022 | 25,462.7 | BEA NIPA Table 1.1.5 |
| 2023 | 27,360.9 | BEA NIPA Table 1.1.5 |
| 2024 | 28,783.4 | BEA advance estimate (Jan 2025) |

- Bureau of Economic Analysis (BEA), *National Income and Product Accounts*, Table 1.1.5 Gross Domestic Product: https://apps.bea.gov/iTable/?reqid=19&step=2

### 2.2 GDP (2025–2026 estimate / projection)

| Year | GDP ($ billions) | Vintage | Source |
|------|------------------|---------|--------|
| 2025 | 29,850 | estimate | BEA Q1–Q4 2024/Q1 2025 annualized trend |
| 2026 | 30,950 | projection | CBO *Budget and Economic Outlook* extrapolation |

2025–2026 figures are **labeled estimate/projection** in all output tables.

### 2.3 Population

US Census Bureau National Population Totals and Components of Change:
- 2020: 331,501,080 (2020 Census apportionment base)
- 2021–2023: Census Vintage 2023 estimates
- 2024–2026: Census projection trend (~0.3%/yr growth)

Source: https://www.census.gov/data/tables/time-series/demo/popest/2020s-national-total.html

### 2.4 Labor Share of Income

Bureau of Labor Statistics / BEA compensation share of GDP:
- 2020: 57.5%
- 2021–2023: 56.8–57.2%
- 2024–2026: 56.5–57.0% (gradual decline with automation)

Reference: Karabarbounis, L. & Neiman, B. (2014). *The Global Decline of the Labor Share*, QJE.

### 2.5 Top AI / Tech Fortune Cohort

Aggregate net worth of the top US AI-linked billionaires (Musk/Tesla, Bezos/Amazon, Zuckerberg/Meta, Huang/Nvidia, Gates/Microsoft, Ellison/Oracle, etc.):

| Year | Aggregate (~$T) | Notes | Source |
|------|-----------------|-------|--------|
| 2020 | 1.8 | Pre-AI boom | Forbes 400 / Bloomberg Billionaires |
| 2021 | 2.2 | Pandemic tech rally | Forbes / Bloomberg |
| 2022 | 1.9 | Market correction | Forbes / Bloomberg |
| 2023 | 3.2 | Generative AI rally begins | Bloomberg Billionaires Index |
| 2024 | 5.5 | NVIDIA / Mag 7 surge | Bloomberg / Forbes (simulator baseline) |
| 2025 | 6.8 | estimate | Bloomberg trend extrapolation |
| 2026 | 8.2 | projection | Cap-weighted AI wealth trajectory |

Sources:
- Forbes 400: https://www.forbes.com/forbes-400/
- Bloomberg Billionaires Index: https://www.bloomberg.com/billionaires/

### 2.6 AI Penetration (share of GDP that is AI-mediated)

This is a **model parameter**, not a direct government statistic. It is calibrated from:

1. **McKinsey Global Institute** (2023), *The Economic Potential of Generative AI* — estimates generative AI could add $2.6–4.4T annually to the global economy; US share ~25–30%.
2. **Stanford HAI** (2024), *AI Index Report* — corporate AI adoption rates, investment, and task-level automation metrics.
3. **Goldman Sachs** (2023) — gen AI could raise global GDP 7% over 10 years.
4. **Acemoglu & Restrepo** (2019) — framework for task-level automation attribution.

| Year | AI Penetration | Rationale |
|------|----------------|-----------|
| 2020 | 8% | Recommendation systems, early ML, warehouse robotics |
| 2021 | 10% | Cloud AI services expansion |
| 2022 | 12% | ChatGPT launch (Nov 2022); limited 2022 impact |
| 2023 | 16% | Enterprise gen-AI adoption wave |
| 2024 | 22% | Agentic AI, coding assistants at scale |
| 2025 | 28% | estimate — AI cap-ex supercycle |
| 2026 | 34% | projection — AI-mediated share of knowledge work |

Penetration = share of sector output where AI performs a material fraction of value-added tasks.

## 3. Simulation Equations

The backcast uses **identical equations** to the forward `SimulationEngine` and `AIProductivityMetrics` classes.

### 3.1 AI Output Value

```
AI_Output(t) = Σ_sectors [ sector_output(t,s) × ai_attribution(s) × penetration(t) ]
```

Sector outputs are scaled from the 2024 baseline economy to each year's GDP.

### 3.2 Human Labor Cost Equivalent

```
Human_Cost(t) = Σ_sectors [ AI_Output(t,s) × labor_intensity(s) × (1 + benefits_overhead) ]
              + displaced_FTEs(t) × avg_wage × (1 + benefits_overhead) × 0.5
```

- `labor_intensity(s)` — sector-specific (knowledge 72%, services 65%, etc.)
- `benefits_overhead` = 28% (employer payroll taxes, healthcare)
- `avg_wage` — derived from GDP × labor_share / total employment

### 3.3 AI Operating Cost

```
AI_Operating_Cost(t) = AI_Output(t) × ai_operating_cost_ratio(t)
```

| Year | AI Op. Cost Ratio | Rationale |
|------|-------------------|-----------|
| 2020 | 9% | Early AI: expensive compute per unit output |
| 2022 | 8.5% | Scale efficiencies begin |
| 2024 | 7.8% | GPU/TPU cost decline |
| 2026 | 7.0% | Inference optimization, distillation |

Reference: Epoch AI compute cost trends; industry estimates 5–10% of AI revenue.

### 3.4 Net Productivity Gain

```
Net_Gain(t) = Human_Cost(t) − AI_Operating_Cost(t)
```

This is the **AI UBI pool** before political capture — the money saved by using AI instead of human labor.

### 3.5 Capturable Revenue

Same `TaxPolicy.computeCapturableRevenue()` as forward scenarios, with two policy counterfactuals:

| Policy | Capture Rate | Description |
|--------|--------------|-------------|
| Moderate | 35% | Approximates observed US retention of tech surplus |
| Strong | 78% | Freedom Dividend scenario (counterfactual full capture) |

Revenue channels: AI GDP dividend, AI wealth tax, fortune windfall/stock tax, flow surplus tax, displacement levy, sovereign fund, backstop.

## 4. Automation Displacement (2020–2026)

Estimated annual FTE displacement (millions), calibrated to BLS occupational outlook and McKinsey automation studies:

| Year | Displaced FTEs (M) |
|------|-------------------|
| 2020 | 0.4 |
| 2021 | 0.6 |
| 2022 | 0.8 |
| 2023 | 1.1 |
| 2024 | 1.4 |
| 2025 | 1.8 |
| 2026 | 2.2 |

## 5. Implementation

Java classes:
- `HistoricalUSData2020_2026` — cited input table
- `HistoricalBackcastEngine` — runs backcast
- `HistoricalTrendReporter` — generates `results/historical/` reports

Run:
```bash
mvn exec:java -Dexec.args="--historical --output results/"
```

Output:
- `results/historical/2020-2026-trends.md` — main trend tables
- `results/historical/2020-2026-sources.md` — per-year citations
- `results/historical/2020-2026-trends.csv` — chart-ready data

## 6. Limitations

1. **AI penetration is estimated**, not directly measured — sensitivity to penetration assumptions is high.
2. **2025–2026 are projections**, not actuals.
3. **Fortune aggregation** is approximate; billionaire net worth fluctuates daily.
4. **Counterfactual human costs** assume humans could scale to match AI output — an upper-bound proxy.
5. **Strong-capture revenue** is a policy counterfactual, not observed federal receipts.

## 7. Bibliography

1. Acemoglu, D. & Restrepo, P. (2019). Automation and New Tasks. *Journal of Economic Perspectives*, 33(2).
2. Bureau of Economic Analysis. National Income and Product Account Tables.
3. Bureau of Labor Statistics. Employment and labor share statistics.
4. Congressional Budget Office. *Budget and Economic Outlook* (2024–2026 editions).
5. Goldman Sachs Global Investment Research. (2023). Generative AI and GDP.
6. Karabarbounis, L. & Neiman, B. (2014). The Global Decline of the Labor Share. *QJE*.
7. McKinsey Global Institute. (2023). The Economic Potential of Generative AI.
8. Stanford HAI. (2024). Artificial Intelligence Index Report.
9. U.S. Census Bureau. National Population Estimates.
10. Bloomberg / Forbes. Billionaire wealth indices (2020–2024).
