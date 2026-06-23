package com.aiubi.report;

import com.aiubi.data.USBaseline2024;
import com.aiubi.justification.NorthStarSalaryAnalyzer;

import java.util.Locale;

/** Shared north-star framing for generated case materials. */
public final class CaseNarrative {

    private CaseNarrative() {}

    public static final double SALARY_TARGET = USBaseline2024.UBI_ANNUAL_SALARY_TARGET;

    public static String headline() {
        return "$250,000 AI Salary for Everyone";
    }

    public static String subhead(NorthStarSalaryAnalyzer.Analysis north) {
        return String.format(Locale.US,
                "The goal: **$%,.0f/year** for every American from AI productivity dividends. "
                        + "Today’s audited fair share is **$%,.0f/year** (%.1f%% of the target). "
                        + "Same mechanism — capture the machine surplus equally — scales from $12k milestones to the north star.",
                SALARY_TARGET, north.perCapitaFairShare2024(), north.pctOfNorthStar2024());
    }

    public static String milestoneLine(NorthStarSalaryAnalyzer.Analysis north, int firstSurplusYear) {
        return String.format(Locale.US,
                "| **Near-term** | **$12k/yr** ($1k/mo) | Sustainable from **%d** (counterfactual) |\n"
                        + "| **2053 path** | **$%,.0f/yr** | If 2024–2053 net gain fully shared (projection) |\n"
                        + "| **North star** | **$%,.0f/yr** | Requires ~**%.1f× GDP** in annual outlay — horizon goal (audit A12) |",
                firstSurplusYear,
                north.perCapitaIfFullyShared2053(),
                SALARY_TARGET,
                north.gdpMultipleRequired());
    }
}
