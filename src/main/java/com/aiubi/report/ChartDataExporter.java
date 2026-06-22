package com.aiubi.report;

import com.aiubi.simulation.SensitivityAnalyzer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/**
 * Exports chart-ready CSV data from simulation results.
 */
public class ChartDataExporter {

    public void exportSensitivityCsv(Path outputPath, List<SensitivityAnalyzer.SensitivityResult> results) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("productivity_growth,capture_rate,ubi_annual,sustainable,first_sustainable_year,cumulative_gap,final_gdp,final_gini\n");

        for (SensitivityAnalyzer.SensitivityResult r : results) {
            sb.append(String.format(Locale.US, "%.4f,%.4f,%.0f,%s,%d,%.0f,%.0f,%.4f\n",
                    r.productivityGrowthRate(),
                    r.captureRate(),
                    r.ubiAnnualAmount(),
                    r.sustainable(),
                    r.firstSustainableYear(),
                    r.cumulativeFiscalGap(),
                    r.finalGdp(),
                    r.finalGini()));
        }

        Files.createDirectories(outputPath.getParent());
        Files.writeString(outputPath, sb.toString());
    }
}
