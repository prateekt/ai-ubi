package com.aiubi.justification;

import com.aiubi.data.FederalProgramBenchmarks;
import com.aiubi.data.FederalProgramBenchmarks.Program;
import com.aiubi.historical.HistoricalBackcastEngine;
import com.aiubi.historical.HistoricalYearResult;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Compares AI net productivity gain and UBI tiers to major federal programs.
 */
public class ProgramComparisonAnalyzer {

    public record Comparison(
            String item,
            double annualAmount,
            double pctOfFederalOutlays,
            double multipleOfSocialSecurity,
            String category
    ) {}

    public List<Comparison> compare2024() {
        List<HistoricalYearResult> history = new HistoricalBackcastEngine().run();
        HistoricalYearResult y2024 = history.stream()
                .filter(r -> r.inputs().year() == 2024)
                .findFirst()
                .orElseThrow();
        double netGain = y2024.productivity().getNetProductivityGain();
        double outlays = FederalProgramBenchmarks.TOTAL_FEDERAL_OUTLAYS;
        double ss = FederalProgramBenchmarks.SOCIAL_SECURITY_OASDI;

        List<Comparison> results = new ArrayList<>();
        results.add(build("AI net productivity gain (2024)", netGain, outlays, ss, "AI surplus"));
        results.add(build("$1,000/mo UBI", com.aiubi.data.USBaseline2024.annualCostForMonthlyUbi(1_000),
                outlays, ss, "UBI tier"));
        results.add(build("$2,000/mo UBI", com.aiubi.data.USBaseline2024.annualCostForMonthlyUbi(2_000),
                outlays, ss, "UBI tier"));

        for (Program p : FederalProgramBenchmarks.programs2024()) {
            if (!p.name().contains("UBI") && !p.name().contains("AI")) {
                results.add(build(p.name(), p.annualSpending(), outlays, ss, "Federal program"));
            }
        }

        results.sort(Comparator.comparingDouble(Comparison::annualAmount).reversed());
        return results;
    }

    private static Comparison build(String name, double amount, double outlays, double ss, String cat) {
        return new Comparison(
                name,
                amount,
                outlays > 0 ? amount / outlays * 100 : 0,
                ss > 0 ? amount / ss : 0,
                cat);
    }
}
