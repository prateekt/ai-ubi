package com.aiubi.data;

/**
 * US economic baseline constants (2024) with cited sources.
 * Values are in nominal USD unless noted as a ratio or rate.
 */
public final class USBaseline2024 {

    private USBaseline2024() {}

    /** US Census Bureau, 2024 estimate. */
    public static final long POPULATION = 334_914_895L;

    /** Bureau of Economic Analysis, nominal GDP 2024. */
    public static final double GDP_NOMINAL = 28_780_000_000_000.0;

    /** Congressional Budget Office / Treasury, federal receipts FY2024. */
    public static final double FEDERAL_RECEIPTS = 4_900_000_000_000.0;

    /** HHS poverty guideline, individual, 48 contiguous states. */
    public static final double POVERTY_THRESHOLD_INDIVIDUAL = 15_060.0;

    /** Policy literature anchors (Yang Freedom Dividend, Widerquist et al.). */
    public static final double UBI_ANCHOR_LOW = 6_000.0;       // $500/mo
    public static final double UBI_ANCHOR_MID = 12_000.0;      // $1,000/mo
    public static final double UBI_ANCHOR_HIGH = 24_000.0;     // $2,000/mo
    public static final double UBI_ANCHOR_LUXURY = 36_000.0;   // $3,000/mo

    /** North-star target: $250,000/yr universal AI salary dividend (elite knowledge-worker parity). */
    public static final double UBI_ANNUAL_SALARY_TARGET = 250_000.0;
    public static final double UBI_MONTHLY_SALARY_TARGET = UBI_ANNUAL_SALARY_TARGET / 12.0;

    /** Monthly UBI equivalents for scenario design. */
    public static final double UBI_MONTHLY_FLOOR = 500.0;
    public static final double UBI_MONTHLY_FREEDOM_DIVIDEND = 1_000.0;
    public static final double UBI_MONTHLY_POVERTY = 1_255.0;  // ~$15,060/yr
    public static final double UBI_MONTHLY_LIVING_WAGE = 2_000.0;
    public static final double UBI_MONTHLY_HIGH = 3_000.0;

    /** Total annual UBI outlay for a monthly amount at baseline population. */
    public static double annualCostForMonthlyUbi(double monthlyAmount) {
        return POPULATION * monthlyAmount * 12.0 * (1.0 + DEFAULT_ADMIN_OVERHEAD);
    }

    /** BLS / Karabarbounis-Neiman labor share of national income. */
    public static final double LABOR_SHARE_OF_INCOME = 0.57;

    /** BEA sector shares of GDP (approximate 2024). */
    public static final double SECTOR_SHARE_AGRICULTURE = 0.01;
    public static final double SECTOR_SHARE_MANUFACTURING = 0.11;
    public static final double SECTOR_SHARE_SERVICES = 0.45;
    public static final double SECTOR_SHARE_KNOWLEDGE = 0.28;
    public static final double SECTOR_SHARE_PUBLIC = 0.15;

    /** AI attribution by sector (share of sector output attributable to AI/automation). */
    public static final double AI_ATTRIBUTION_AGRICULTURE = 0.15;
    public static final double AI_ATTRIBUTION_MANUFACTURING = 0.35;
    public static final double AI_ATTRIBUTION_SERVICES = 0.25;
    public static final double AI_ATTRIBUTION_KNOWLEDGE = 0.55;
    public static final double AI_ATTRIBUTION_PUBLIC = 0.10;

    /** Baseline unemployment rate (BLS U-3, 2024). */
    public static final double BASELINE_UNEMPLOYMENT_RATE = 0.041;

    /** Baseline CPI inflation (2024). */
    public static final double BASELINE_INFLATION_RATE = 0.029;

    /** Federal debt held by public / GDP (CBO, 2024). */
    public static final double BASELINE_DEBT_TO_GDP = 0.97;

    /** Baseline Gini coefficient (Census ACS). */
    public static final double BASELINE_GINI = 0.485;

    /** Labor force participation rate (BLS, 2024). */
    public static final double LABOR_FORCE_PARTICIPATION = 0.625;

    /** Annual population growth rate (Census projections). */
    public static final double POPULATION_GROWTH_RATE = 0.003;

    /** UBI program administrative overhead as fraction of outlays. */
    public static final double DEFAULT_ADMIN_OVERHEAD = 0.03;

    /** Default simulation horizon in years. */
    public static final int DEFAULT_HORIZON_YEARS = 30;

    /** Base simulation year. */
    public static final int BASE_YEAR = 2024;

    /**
     * Aggregate net worth of top AI/tech fortunes (Musk, Bezos, Zuckerberg, Huang/Nvidia, etc.).
     * Bloomberg Billionaires Index / Forbes 2024 aggregate for top AI-linked fortunes.
     */
    public static final double TOP_AI_FORTUNE_STOCK = 5_500_000_000_000.0;

    /** Alaska Permanent Fund dividend, 2024 (APFC). */
    public static final double ALASKA_PFD_ANNUAL = 1_702.0;

    /** US median household income, 2023 (Census ACS). */
    public static final double MEDIAN_HOUSEHOLD_INCOME = 74_580.0;

    /** Federal minimum wage annualized at 2,080 hours ($7.25/hr). */
    public static final double FEDERAL_MIN_WAGE_ANNUAL = 15_080.0;

    /** Average individual federal income tax liability proxy (Tax Foundation / IRS, 2024). */
    public static final double AVG_FED_INCOME_TAX_INDIVIDUAL = 12_000.0;

    /** US household net worth (Federal Reserve Z.1, 2024 Q4, trillions). */
    public static final double HOUSEHOLD_NET_WORTH = 147_000_000_000_000.0;

    /** US household net worth / GDP ratio (Federal Reserve Z.1, 2024). */
    public static final double WEALTH_TO_GDP_RATIO = 5.1;

    /** Tech/AI fortunes grow faster than headline GDP, but not without bound. */
    public static final double WEALTH_GROWTH_MULTIPLIER = 0.8;

    /** Maximum annual appreciation rate for top AI fortune cohort. */
    public static final double MAX_FORTUNE_GROWTH_RATE = 0.08;

    /** AI compute/energy/maintenance as fraction of AI-attributed output value (industry estimates 5–10%). */
    public static final double AI_OPERATING_COST_RATIO = 0.07;

    /** Employer payroll burden above wages (taxes, benefits, healthcare). */
    public static final double LABOR_BENEFITS_OVERHEAD = 0.28;

    /** Weighted average AI attribution across sectors (for GDP/wealth share). */
    public static final double WEIGHTED_AI_ATTRIBUTION = 0.38;

    /**
     * $500/month UBI total annual cost at baseline population (~$2.01T).
     * Illustrates scale: one trillionaire net worth ≈ 50% of one year's program cost.
     */
    public static double modestUbiAnnualCost() {
        return POPULATION * UBI_ANCHOR_LOW * (1.0 + DEFAULT_ADMIN_OVERHEAD);
    }

    /** Annual cost of $250k/yr AI salary dividend for all residents (~$86T at 2024 population). */
    public static double salaryDividendAnnualCost() {
        return annualCostForMonthlyUbi(UBI_MONTHLY_SALARY_TARGET);
    }

    /** AI-attributed household wealth stock given GDP and penetration. */
    public static double estimatedAiAttributedWealth(double gdp, double aiPenetration) {
        return gdp * WEALTH_TO_GDP_RATIO * aiPenetration * WEIGHTED_AI_ATTRIBUTION;
    }
}
