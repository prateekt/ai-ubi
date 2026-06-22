package com.aiubi.data;

/**
 * US federal spending benchmarks (FY2024, CBO/Treasury) for scale comparisons.
 */
public final class FederalProgramBenchmarks {

    private FederalProgramBenchmarks() {}

    public record Program(String name, double annualSpending, String source) {}

    /** CBO FY2024 outlays. */
    public static final double SOCIAL_SECURITY_OASDI = 1_400_000_000_000.0;
    public static final double MEDICARE = 900_000_000_000.0;
    public static final double MEDICAID_CHIP = 650_000_000_000.0;
    public static final double DEFENSE_DISCRETIONARY = 900_000_000_000.0;
    public static final double SNAP = 110_000_000_000.0;
    public static final double EARNED_INCOME_TAX_CREDIT = 70_000_000_000.0;
    public static final double TOTAL_FEDERAL_OUTLAYS = 6_800_000_000_000.0;

    public static Program[] programs2024() {
        return new Program[] {
                new Program("Social Security (OASDI)", SOCIAL_SECURITY_OASDI, "CBO FY2024"),
                new Program("Medicare", MEDICARE, "CBO FY2024"),
                new Program("Medicaid & CHIP", MEDICAID_CHIP, "CBO FY2024"),
                new Program("Defense (discretionary)", DEFENSE_DISCRETIONARY, "CBO FY2024"),
                new Program("$1,000/mo AI UBI", USBaseline2024.annualCostForMonthlyUbi(1_000), "Simulator"),
                new Program("$500/mo AI UBI", USBaseline2024.annualCostForMonthlyUbi(500), "Simulator"),
                new Program("SNAP (food stamps)", SNAP, "USDA FY2024"),
                new Program("EITC", EARNED_INCOME_TAX_CREDIT, "Treasury FY2024"),
                new Program("Total federal outlays", TOTAL_FEDERAL_OUTLAYS, "CBO FY2024"),
        };
    }
}
