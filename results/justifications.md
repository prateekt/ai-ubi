# AI UBI: Extended Justifications, Stats & Measures

*Auto-generated from simulator. See also [the-case-for-ai-ubi.md](../docs/the-case-for-ai-ubi.md).*

## 1. Per-capita AI dividend (if surplus fully shared)

Net productivity gain divided equally among all residents — the **fair-share benchmark** before any capture policy.

| Year | Vintage | Per Capita/yr | Per Capita/mo | Poverty Coverage | Median Income Boost |
|------|---------|---------------|---------------|------------------|---------------------|
| 2020 | actual | $1,289 | $107/mo | 9% | +2% |
| 2021 | actual | $1,800 | $150/mo | 12% | +2% |
| 2022 | actual | $2,368 | $197/mo | 16% | +3% |
| 2023 | actual | $3,390 | $283/mo | 23% | +5% |
| 2024 | actual | $4,903 | $409/mo | 33% | +7% |
| 2025 | estimate | $6,484 | $540/mo | 43% | +9% |
| 2026 | projection | $8,178 | $681/mo | 54% | +11% |

**2024 (historical, ACTUAL/ESTIMATE):** Fair share **$409/month** — **33% of poverty line**, **3x Alaska PFD** ($1,702/yr).

## 2. UBI affordability index

`Affordability = Net Productivity Gain ÷ UBI Program Cost`

Values > 1.0 mean AI-vs-human savings alone could fund the entire program (before wealth taxes). Values > 0.5 mean savings cover at least half.

| Year | $500/mo | $1,000/mo | $2,000/mo | $3,000/mo |
|------|---------|-----------|-----------|----------|
| 2020 | 0.21 | 0.10 | 0.05 | 0.03 |
| 2024 | 0.79 | 0.40 | 0.20 | 0.13 |
| 2026 | 1.33 | 0.67 | 0.33 | 0.22 |
| 2053 | 13.61 | 6.81 | 3.40 | 2.27 |

## 3. Surplus vs. federal budget scale

| Measure | 2024 Value | Comparison |
|--------|------------|------------|
| Net productivity gain | $1.64T | **34% of federal receipts** ($4.9T) |
| Net gain as % of GDP | 5.7% | Entire Social Security OASDI ~4.9% of GDP |
| $1,000/mo UBI cost | $4.14T | 14.4% of GDP, 2.8% of household net worth |
| Top AI fortunes | $5.50T | **1.3 years** of $1k/mo UBI |

## 4. Displacement compensation ratio

Could AI savings fully compensate displaced workers? `Ratio = Net Gain ÷ Annual loaded wage bill of displaced FTEs`

| Year | Displaced (M FTE) | Compensation Ratio |
|------|-----------------|--------------------|
| 2020 | 0.4 | **11.1x** |
| 2024 | 1.4 | **8.9x** |
| 2026 | 2.2 | **8.9x** |

By 2024, AI productivity savings exceed displaced workers' loaded wage bill by **8.9x** — enough to fund both UBI and retraining.

## 5. Minimum capture rate for sustainability

Binary search over capture rate (Freedom Dividend tax stack, 5% AI growth, surplus by 2034):

| UBI Level | Monthly | Min Capture | First Surplus Year |
|-----------|---------|-------------|--------------------|
| Floor | $500/mo | **14%** | 2034 |
| Freedom Dividend | $1,000/mo | **32%** | 2034 |
| Living Wage | $2,000/mo | **69%** | 2034 |
| High | $3,000/mo | **95%** | N/A |

Even **$2,000/month** requires only ~69% capture — not 100% confiscation of AI wealth.

## 6. Stress tests (robustness)

| Test | 2024 Net Gain | Human/AI | $1k Affordability | Sustainable? |
|------|---------------|----------|-------------------|-------------|
| Baseline historical | $1.64T | 11.3x | 40% | No |
| Half penetration | $866.62B | 11.9x | 21% | No |
| Double AI operating cost | $1.48T | 5.7x | 36% | No |
| Combined pessimistic (historical) | $787.22B | 6.0x | 19% | No |
| Freedom Dividend (baseline) | $1.55T | 12.5x | 37% | Yes (2026) |
| Low growth stress | $1.51T | 12.5x | 37% | Yes (2026) |
| Moderate capture stress | $1.55T | 12.5x | 37% | Yes (2030) |
| Combined forward pessimistic | $1.51T | 12.5x | 37% | Yes (2033) |

Even at **half penetration** and **double AI operating cost**, 2024 net gain remains **$787.22B** with human/AI ratio **6.0x**.

## 7. Inequality: UBI vs. concentration

| Scenario | Gini 2024 | Gini 2053 | Δ Gini | Debt/GDP 2053 |
|----------|-----------|-----------|--------|---------------|
| Baseline (no UBI) | 0.485 | 0.486 | +0.001 | 54.8% |
| Freedom Dividend ($1k/mo) | 0.485 | 0.481 | -0.004 | 19.2% |
| Concentration Failure ($1k/mo) | 0.485 | 0.483 | -0.002 | 76.3% |

UBI redistribution **reduces Gini** vs. baseline while concentration failure raises inequality despite identical AI productivity growth.

## 8. Sensitivity grid summary

Default grid: 6 growth rates × 8 capture rates × 6 UBI levels = 288 combinations.

- **9%** of combinations are fiscally sustainable
- **14 / 48** sustainable at $1,000/mo across all growth/capture pairs
- See [`sensitivity/capture_vs_ubi.md`](sensitivity/capture_vs_ubi.md) for full matrix

## 9. Additional strong justifications

### 9.1 Returns to scale (Alaska model)

The Alaska Permanent Fund pays ~$1,700/yr per resident from **resource rents**. AI productivity is the 21st-century resource rent — inexhaustible, scalable, and already **3x** larger per capita than the PFD in 2024.

### 9.2 Labor share decline (Karabarbounis-Neiman)

US labor share fell from ~65% (1970s) to ~57% (2024). AI accelerates this. UBI is a **countervailing claim** on capital's rising share — not welfare, but a dividend on capital-intensive production the public enabled.

### 9.3 Median income stagnation vs. AI wealth

Median household income: **$74,580** (Census 2023). Per-capita AI net gain 2024: **$4,903** (+**7%** boost if shared). Meanwhile top AI fortunes grew **$3.7T** (2020→2024).

### 9.4 Minimum wage floor

Federal minimum wage annualized: **$15,080**. Per-capita AI savings 2024 = **0.3x** minimum wage — before any UBI payment.

### 9.5 Administrative efficiency

UBI admin overhead: **3%** (simulator default). US means-tested programs: 15–30% overhead (CBPP). Universal equal payments minimize bureaucracy.

### 9.6 Sovereign wealth precedent

Norway Government Pension Fund (~$1.6T), Alaska PFD, Singapore Temasek — sovereign claims on productive capital are established policy. AI infrastructure is the natural next asset class for public stakes.

### 9.7 Net gain growth rate

Net productivity gain CAGR 2020–2026: **40%**/yr — faster than GDP, federal receipts, or any existing federal program. The funding base **outgrows** UBI cost in strong-capture scenarios.

---

## Data sources for benchmarks

| Benchmark | Value | Source |
|-----------|-------|--------|
| Federal receipts | $4.9T | CBO/Treasury FY2024 |
| Poverty guideline | $15,060/yr | HHS 2024 |
| Median household income | $74,580 | Census ACS 2023 |
| Alaska PFD | $1,702/yr | APFC 2024 |
| Household net worth | $147T | Fed Z.1 2024 |
