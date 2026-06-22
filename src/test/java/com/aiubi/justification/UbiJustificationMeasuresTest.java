package com.aiubi.justification;

import com.aiubi.historical.HistoricalBackcastEngine;
import com.aiubi.historical.HistoricalYearResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UbiJustificationMeasuresTest {

    @Test
    void perCapitaDividendPositiveFor2024() {
        List<HistoricalYearResult> history = new HistoricalBackcastEngine().run();
        HistoricalYearResult y2024 = history.stream()
                .filter(r -> r.inputs().year() == 2024).findFirst().orElseThrow();

        var m = UbiJustificationMeasures.from(
                y2024.inputs().year(), y2024.inputs().population(),
                y2024.inputs().gdpNominal(), y2024.productivity(),
                y2024.inputs().topAiFortuneStock(), y2024.inputs().displacementFteMillions());

        assertTrue(m.perCapitaNetGain() > 3_000);
        assertTrue(m.perCapitaMonthlyIfFullyShared() > 250);
        assertTrue(m.povertyThresholdCoverage() > 25);
        assertTrue(m.humanToAiRatio() > 8);
    }

    @Test
    void halfPenetrationStillShowsStrongRatio() {
        List<HistoricalYearResult> history = new HistoricalBackcastEngine().run(0.5, 1.0);
        HistoricalYearResult y2024 = history.stream()
                .filter(r -> r.inputs().year() == 2024).findFirst().orElseThrow();

        assertTrue(y2024.productivity().getHumanToAiCostRatio() > 5);
        assertTrue(y2024.productivity().getNetProductivityGain() > 500_000_000_000.0);
    }
}
