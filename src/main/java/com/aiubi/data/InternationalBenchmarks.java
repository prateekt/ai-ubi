package com.aiubi.data;

/**
 * International UBI, sovereign wealth, and AI policy precedents with cited sources.
 */
public final class InternationalBenchmarks {

    private InternationalBenchmarks() {}

    public record Precedent(
            String country,
            String program,
            Double perCapitaAnnualUsd,
            String fundingModel,
            String source,
            String relevance,
            String caveat
    ) {}

    public static Precedent[] precedents() {
        return new Precedent[] {
                new Precedent("United States (Alaska)", "Permanent Fund Dividend", 1_702.0,
                        "Oil resource rent → sovereign fund → equal annual dividend",
                        "APFC 2024", "Proves equal per-capita dividends from productive capital at scale",
                        "Annual cash payment; not wealth stock"),
                new Precedent("Norway", "Government Pension Fund Global", null,
                        "Oil revenue → ~$1.6T sovereign fund; not annual per-capita cash dividend",
                        "NBIM 2024", "Sovereign wealth model; AI fund is direct analog",
                        "Fund assets ≠ annual payout; do not cite as yearly income"),
                new Precedent("Iran", "Subsidy reform cash transfers", 1_200.0,
                        "Universal cash transfer replacing fuel subsidies (2010 reform)",
                        "IMF / World Bank", "Large-economy universal transfer precedent",
                        "One-time reform context; not AI-linked"),
                new Precedent("Kenya", "GiveDirectly basic income RCT", 600.0,
                        "12-year longitudinal RCT in low-income counties",
                        "Haushofer & Shapiro; GiveDirectly", "Long-run UBI evidence: wellbeing, business creation",
                        "NGO-funded pilot; not national policy"),
                new Precedent("Finland", "Basic income experiment", 6_000.0,
                        "2-year RCT (2017–2018), 2,000 participants",
                        "Kela 2018", "Modest employment effects; large wellbeing gains",
                        "Small sample; not national scale"),
                new Precedent("Mongolia", "Child Money Programme", 300.0,
                        "Mineral wealth dividend to children",
                        "UNICEF", "Resource-to-citizen transfer precedent",
                        "Children only; not universal adult UBI"),
                new Precedent("Singapore", "Temasek / GIC", null,
                        "State ownership of strategic assets; implicit citizen stake",
                        "Temasek Annual Report", "State equity in productive infrastructure",
                        "No universal cash dividend"),
                new Precedent("EU", "AI Act", null,
                        "Regulatory framework for AI deployment and compliance",
                        "EU AI Act 2024", "Global governance race; distribution is separate policy choice",
                        "Regulation ≠ redistribution"),
        };
    }

    /** McKinsey 2023: global generative AI GDP potential (annual, high estimate). */
    public static final double MCKINSEY_GLOBAL_GENAI_HIGH_TRILLIONS = 4.4;

    /** US share of global GDP (~25%). */
    public static final double US_GDP_GLOBAL_SHARE = 0.25;
}
