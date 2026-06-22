package com.aiubi;

import com.aiubi.report.CaseForUbiReporter;
import com.aiubi.report.GreatCaseReporter;
import com.aiubi.report.CaseAuditReporter;
import com.aiubi.report.WorldClassCaseReporter;
import com.aiubi.report.JustificationReporter;
import com.aiubi.report.ChartDataExporter;
import com.aiubi.report.HistoricalTrendReporter;
import com.aiubi.report.MarkdownReporter;
import com.aiubi.historical.HistoricalBackcastEngine;
import com.aiubi.historical.HistoricalYearResult;
import com.aiubi.simulation.Scenario;
import com.aiubi.simulation.ScenarioLoader;
import com.aiubi.simulation.SensitivityAnalyzer;
import com.aiubi.simulation.SimulationEngine;
import com.aiubi.model.MacroState;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) throws Exception {
        Path outputDir = Paths.get("results");
        boolean runAll = false;
        boolean runSensitivity = false;
        boolean runHistorical = false;
        boolean runJustifications = false;

        for (int i = 0; i < args.length; i++) {
            if ("--run-all".equals(args[i])) {
                runAll = true;
            } else if ("--sensitivity".equals(args[i])) {
                runSensitivity = true;
            } else if ("--historical".equals(args[i])) {
                runHistorical = true;
            } else if ("--justifications".equals(args[i])) {
                runJustifications = true;
            } else if ("--output".equals(args[i]) && i + 1 < args.length) {
                outputDir = Paths.get(args[++i]);
            }
        }

        if (!runAll && !runSensitivity && !runHistorical && !runJustifications) {
            runAll = true;
            runSensitivity = true;
            runHistorical = true;
            runJustifications = true;
        }

        ScenarioLoader loader = new ScenarioLoader();
        MarkdownReporter reporter = new MarkdownReporter();
        Path scenariosDir = Paths.get("scenarios");

        if (runAll) {
            List<Scenario> scenarios = loader.loadAllFromDirectory(scenariosDir);
            List<MarkdownReporter.ScenarioResult> results = new ArrayList<>();

            for (Scenario scenario : scenarios) {
                SimulationEngine engine = new SimulationEngine(scenario);
                List<MacroState> history = engine.run();
                results.add(new MarkdownReporter.ScenarioResult(scenario, history));
                Path scenariosOut = outputDir.resolve("scenarios");
                reporter.writeScenarioDetail(scenariosOut, scenario, history);
                reporter.writeRevenueBreakdown(scenariosOut, scenario, history);
                reporter.writeProductivityReport(
                        outputDir.resolve("productivity"), scenario, history);
                System.out.println("Ran scenario: " + scenario.getName());
            }

            reporter.writeSummary(outputDir, results);
            reporter.writeRevenueSummary(outputDir, results);
            reporter.writeProductivitySummary(outputDir, results);
            reporter.updateReadmeResultsBlock(Paths.get("README.md"), outputDir.resolve("summary.md"));
            System.out.println("Wrote results to " + outputDir);
        }

        if (runSensitivity) {
            System.out.println("Running sensitivity analysis...");
            SensitivityAnalyzer analyzer = new SensitivityAnalyzer(30);
            List<SensitivityAnalyzer.SensitivityResult> sensitivityResults = analyzer.runDefaultGrid();
            reporter.writeSensitivityReport(outputDir.resolve("sensitivity"), sensitivityResults);
            new ChartDataExporter().exportSensitivityCsv(
                    outputDir.resolve("sensitivity").resolve("grid.csv"), sensitivityResults);
            System.out.println("Wrote sensitivity results");
        }

        if (runHistorical) {
            System.out.println("Running historical backcast (2020–2026)...");
            List<HistoricalYearResult> historical = new HistoricalBackcastEngine().run();
            new HistoricalTrendReporter().writeAll(outputDir.resolve("historical"), historical);
            System.out.println("Wrote historical trends to " + outputDir.resolve("historical"));
        }

        if (runAll || runHistorical) {
            new CaseForUbiReporter().write(outputDir.resolve("the-case.md"));
            System.out.println("Wrote narrative brief to " + outputDir.resolve("the-case.md"));
        }

        if (runAll || runJustifications) {
            System.out.println("Generating justification stats and stress tests...");
            new JustificationReporter().writeAll(outputDir);
            System.out.println("Wrote justifications to " + outputDir);
        }

        if (runAll || runHistorical || runJustifications) {
            new CaseAuditReporter().write(outputDir.resolve("audit.md"));
            System.out.println("Wrote audit report to " + outputDir.resolve("audit.md"));
            new WorldClassCaseReporter().write(outputDir.resolve("world-class-case.md"));
            System.out.println("Wrote world-class case to " + outputDir.resolve("world-class-case.md"));
            new GreatCaseReporter().writeAll(outputDir);
            System.out.println("Wrote great case (brief.html, slides, executive summary) to " + outputDir);
        }
    }
}
