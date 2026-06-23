# AI-Funded UBI — FAQ (Objections Answered)

*12/12 audit checks passed · [audit](audit.md) · [evidence standards](../docs/evidence-standards.md)*

### Can productivity savings alone fund $1,000/month UBI?

**No — and we are explicit about it.** The net productivity pool ($1.64T/yr) covers **40%** of a $1k/mo UBI ($4.14T/yr). Fortune stock taxes, AI GDP dividends, and wealth taxes close the gap under the Freedom Dividend scenario. Audit check A8 enforces this honesty.

### What if AI adoption is slower or costs are higher?

We stress-test **half penetration** and **double operating cost** together. The 2024 human/AI ratio falls to **6.0×** (vs. 11.3× baseline) — still strongly positive. Net gain remains material. See stress tests in justifications.md.

### Isn't AI output double-counted in GDP?

We anchor AI output to BEA nominal GDP and Stanford HAI adoption proxies — not vendor revenue hype. Human labor cost uses loaded wages (BLS/Census). Operating cost uses a conservative 7–9%% of output ratio. See docs/historical-methodology.md and audit check A2 (GDP anchor).

### Won't UBI cause runaway inflation?

The simulator models inflation via sectoral pass-through. UBI funded by wealth capture transfers existing surplus — it does not print money ex nihilo. Real binding risk is **capture failure**, not demand-pull inflation from dividends alone.

### Why not just retrain displaced workers?

Retraining is complementary, not substitutive. AI already saves **$1.64T/yr** whether displaced workers find new jobs. Without redistribution, shareholders keep that windfall while workers bear displacement costs.

### Is this socialism?

It's the **Alaska Permanent Fund model** applied to AI productivity instead of oil royalties — a universal dividend from a shared resource windfall. Ownership stays private; a portion of AI-linked surplus is captured for equal per-capita distribution.

### How does this compare to existing federal programs?

AI net productivity gain ($1.64T) is **1.2×** Social Security OASDI and **24%** of total federal outlays. See [comparison.md](comparison.md) for full table.

### When could $1k/mo UBI be fiscally sustainable?

Under the **Freedom Dividend** scenario (78% capture, stated tax stack): from **2026** — labeled **COUNTERFACTUAL** in evidence standards. Under **concentration failure** (10% capture): never; **$118.45T** cumulative gap by 2053.

### Who built this and can I verify it?

Open-source Java simulator. Run `mvn test` (39+ tests) and `mvn exec:java -Dexec.args="--output results/"`. Every headline number traces to audited code paths. Regenerate [index.html](index.html) anytime.

