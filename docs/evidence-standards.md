# Evidence Standards

Every number in the AI-UBI public case carries an **epistemic status**. This document defines what we claim, what we do not claim, and how to cite simulator output correctly.

## Classification system

| Status | Definition | Citation requirement |
|--------|------------|-------------------|
| **ACTUAL** | Published government or market data | BEA table, Census vintage, Forbes/Bloomberg date |
| **ESTIMATE** | Model parameter calibrated to industry studies | McKinsey, Stanford HAI, Epoch AI source |
| **PROJECTION** | Extrapolation beyond last actual year | Label year; cite CBO or trend method |
| **COUNTERFACTUAL** | Policy simulation, not observed fiscal data | State tax policy stack; never cite as federal receipts |

Run `mvn test` — the **Case Audit** (`results/audit.md`) must show **11/11 PASS** before external publication.

---

## Rock-solid claims (audited)

These pass all 11 automated checks in `CaseAuditValidator` and survive the combined pessimistic stress band (50% penetration, 200% AI op-cost):

| Claim | 2024 | Audit ID |
|-------|------|----------|
| Net productivity gain | ~$1.6T | A1, A7, A10 |
| Human/AI ratio | ~11× (floor: 6×) | A3 |
| Cumulative 2020–2024 | ~$4.6T actual | A10 |
| Pool alone funds $1k UBI | **No** — only ~40% | A8 |

Full $1k/mo UBI requires wealth taxes on concentrated AI fortunes — honesty check A8, funding stack in live report.

---

## Claims requiring COUNTERFACTUAL label

| Claim | Why counterfactual |
|-------|-------------------|
| "Strong-capture revenue $4.8T in 2024" | Assumes 78% capture + fortune stock tax — not observed |
| "Fiscal surplus for $1k/mo UBI from 2024" | Requires full Freedom Dividend tax stack |
| "Sustainable from 2026" | Forward simulation with 78% capture |
| "Minimum 32% capture for $1k/mo" | Policy threshold analysis, not current law |

**Never cite counterfactual revenue as federal receipts or observed tax collections.**

---

## Honest funding math (critical)

The productivity pool alone **does not** fund full UBI in 2024:

```
2024 net productivity gain:     ~$1.64T   (100%)
$1,000/mo UBI cost:             ~$4.14T   (253%)
Gap from pool alone:            ~$2.50T   (requires wealth taxes)
```

The case is **not** "AI savings pay for UBI directly." The case is:

1. AI creates a **$1.6T/yr pool** (human cost − AI cost) — rock solid
2. Concentrated AI wealth adds **$5.5T+** in capturable stock — observable
3. A **policy stack** (GDP dividend + fortune tax + sovereign fund) closes the gap — simulated under stated assumptions

See `results/audit.md` and funding stack tables in `results/world-class-case.md`.

---

## What we do NOT claim

1. **We do not claim** BEA officially measures "AI GDP" — we estimate it via attribution × penetration
2. **We do not claim** humans could literally scale to match all AI output — human cost is an **upper-bound proxy**
3. **We do not claim** UBI is free — it requires explicit wealth/output taxation
4. **We do not claim** 2025–2026 figures are actuals — they are projections
5. **We do not claim** 100% capture is feasible or desirable — we model 10–80% ranges
6. **We do not claim** no labor-supply or inflation effects — simulator models simplified feedbacks
7. **We do not claim** international precedents are identical — they are **institutional analogies**

---

## Stress-test standards

A claim is **robust** only if it holds under the **combined pessimistic** band:
- 50% of calibrated AI penetration
- 200% of calibrated AI operating cost

As of the latest audit, even this band yields **~$790B/yr** net gain and **~6×** human/AI ratio in 2024.

---

## Falsification criteria

The case fails if any of these become true by 2030:

1. Human/AI cost ratio falls below **2×** for three consecutive years
2. AI-attributed output stagnates below **$500B/yr** despite >$100B annual AI capex
3. Capture rate remains **<15%** with no sovereign fund and no UBI pilot funding path
4. AI penetration in knowledge work remains **<5%** (Stanford HAI adoption metrics)

---

## Audit checklist (automated)

| ID | Check |
|----|-------|
| A1 | Cumulative net gain = sum of annual gains |
| A2 | 2024 GDP matches BEA baseline |
| A3 | Human/AI ratio ≥ 5× in stress bands |
| A4 | Affordability index arithmetic |
| A5 | Freedom Dividend sustainable |
| A6 | Concentration Failure not sustainable |
| A7 | Low band still positive |
| A8 | 2024 pool alone < UBI cost (honesty) |
| A9 | Strong capture >> moderate (counterfactual) |
| A10 | 2020–2024 actual cumulative in range |
| A11 | Policy revenue > productivity pool |

```bash
mvn test && mvn exec:java -Dexec.args="--output results/"
# Verify: results/audit.md shows 11/11 PASS
```
