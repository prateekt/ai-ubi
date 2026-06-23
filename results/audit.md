# Case Audit Report

Internal consistency checks for the AI-UBI public case. **All checks must pass** before citing headline numbers externally.

## Summary: 12 / 12 passed — **AUDIT PASSED**

| ID | Check | Status | Detail |
|----|-------|--------|--------|
| A1 | Cumulative net gain equals sum of annual gains | PASS | sum=9521987647798 reported=9521987647798 diff=0 |
| A2 | 2024 GDP matches BEA baseline | PASS | historical=28783400000000 baseline=28780000000000 |
| A3 | Human/AI ratio ≥ 5× in all stress bands | PASS | min ratio=5.96x |
| A4 | Affordability index arithmetic correct | PASS | computed=0.3966 expected=0.3966 |
| A5 | Freedom Dividend ($1k/mo, 78% capture) is fiscally sustainable | PASS | first surplus year=2026 |
| A6 | Concentration Failure (10% capture) is NOT sustainable | PASS | cumulative gap=1.1845077411952144E14 |
| A7 | Low confidence band still shows substantial surplus | PASS | net gain=826920500409 ratio=7.9x |
| A8 | 2024 net gain alone < $1k/mo UBI cost (wealth taxes required) | PASS | net gain=1641936431358 ubi=4139548102200 ratio=40% |
| A9 | Strong-capture revenue is policy counterfactual (>> moderate) | PASS | moderate=328816133387 strong=4836167750544 |
| A10 | 2020–2024 actual-only cumulative net gain in expected range | PASS | actual cumulative=4591065505874 |
| A11 | Policy revenue includes wealth taxes beyond productivity pool | PASS | 2026 revenue=4543469586548 pool=1961284235010 |
| A12 | $250k/yr AI salary dividend cost exceeds 2024 GDP (horizon target) | PASS | salary dividend=86240585462500 gdp=28780000000000 multiple=3.0x |

## What these checks guarantee

1. **Arithmetic integrity** — cumulative gains, affordability indices, GDP anchors
2. **Robustness floor** — human/AI ratio ≥ 5× even in pessimistic stress bands
3. **Honest funding math** — 2024 productivity pool alone does NOT cover full $1k/mo UBI
4. **Policy labeling** — strong-capture revenue is counterfactual, not observed receipts
5. **Scenario coherence** — Freedom Dividend sustainable; Concentration Failure is not
6. **Revenue stack** — UBI funding requires wealth taxes, not just productivity savings

## Epistemic classification

| Status | Meaning | Example |
|--------|---------|--------|
| **ACTUAL** | Government/market data | BEA GDP 2024, Census population |
| **ESTIMATE** | Cited model parameter | AI penetration rate, op-cost ratio |
| **PROJECTION** | Extrapolated | 2025–2026 GDP, fortune trajectories |
| **COUNTERFACTUAL** | Policy simulation | Strong-capture revenue, Freedom Dividend sustainability |

See [evidence-standards.md](../docs/evidence-standards.md) for full standards.
