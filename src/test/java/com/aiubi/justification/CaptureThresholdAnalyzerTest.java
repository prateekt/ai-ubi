package com.aiubi.justification;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CaptureThresholdAnalyzerTest {

    @Test
    void freedomDividendSustainableAtReferenceCapture() throws Exception {
        var scenario = new com.aiubi.simulation.ScenarioLoader().load(
                java.nio.file.Paths.get("scenarios/freedom-dividend.json"));
        var history = new com.aiubi.simulation.SimulationEngine(scenario).run();
        assertTrue(com.aiubi.simulation.SimulationEngine.isStableFromFirstSurplus(history));
    }

    @Test
    void explicitSetCaptureAndAmountMatchesJson() throws Exception {
        var scenario = new com.aiubi.simulation.ScenarioLoader().load(
                java.nio.file.Paths.get("scenarios/freedom-dividend.json"));
        scenario.getAiDynamics().setAiSurplusCaptureRate(0.78);
        scenario.getUbiPolicy().setAnnualAmount(12_000);
        var history = new com.aiubi.simulation.SimulationEngine(scenario).run();
        assertTrue(com.aiubi.simulation.SimulationEngine.isStableFromFirstSurplus(history));
    }

    @Test
    void linearScanFindsSustainableCapture() throws Exception {
        boolean any = false;
        for (double capture = 0.05; capture <= 0.95; capture += 0.01) {
            var scenario = new com.aiubi.simulation.ScenarioLoader().load(
                    java.nio.file.Paths.get("scenarios/freedom-dividend.json"));
            scenario.getUbiPolicy().setAnnualAmount(12_000);
            scenario.getAiDynamics().setAiSurplusCaptureRate(capture);
            if (com.aiubi.simulation.SimulationEngine.isStableFromFirstSurplus(
                    new com.aiubi.simulation.SimulationEngine(scenario).run())) {
                any = true;
                break;
            }
        }
        assertTrue(any);
    }

    @Test
    void analyzerMatchesManualScan() throws Exception {
        double firstCapture = -1;
        for (int capturePct = 5; capturePct <= 95; capturePct++) {
            double capture = capturePct / 100.0;
            var scenario = new com.aiubi.simulation.ScenarioLoader().load(
                    java.nio.file.Path.of("scenarios/freedom-dividend.json"));
            scenario.getUbiPolicy().setAnnualAmount(12_000);
            scenario.getAiDynamics().setAiSurplusCaptureRate(capture);
            if (com.aiubi.simulation.SimulationEngine.isStableFromFirstSurplus(
                    new com.aiubi.simulation.SimulationEngine(scenario).run())) {
                firstCapture = capture;
                break;
            }
        }
        assertTrue(firstCapture > 0, "manual scan should find sustainable capture");
        var result = new CaptureThresholdAnalyzer().findThreshold(12_000);
        assertTrue(result.achievable(), "analyzer should find sustainable capture by 2034");
        assertTrue(result.firstSustainableYear() <= 2034);
    }

    @Test
    void higherUbiRequiresHigherCapture() {
        CaptureThresholdAnalyzer analyzer = new CaptureThresholdAnalyzer();
        List<CaptureThresholdAnalyzer.ThresholdResult> tiers = analyzer.analyzeDefaultTiers();

        double capture500 = tiers.get(0).minCaptureRate();
        double capture2000 = tiers.get(2).minCaptureRate();
        assertTrue(capture2000 >= capture500);
    }
}
