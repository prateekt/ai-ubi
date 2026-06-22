package com.aiubi.historical;

import com.aiubi.data.HistoricalUSData2020_2026;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HistoricalBackcastEngineTest {

    @Test
    void covers2020Through2026() {
        List<HistoricalYearResult> results = new HistoricalBackcastEngine().run();
        assertEquals(7, results.size());
        assertEquals(2020, results.get(0).inputs().year());
        assertEquals(2026, results.get(results.size() - 1).inputs().year());
    }

    @Test
    void aiOutputAndNetGainGrowOverTime() {
        List<HistoricalYearResult> results = new HistoricalBackcastEngine().run();
        for (int i = 1; i < results.size(); i++) {
            assertTrue(results.get(i).productivity().getAiOutputValue()
                    > results.get(i - 1).productivity().getAiOutputValue());
            assertTrue(results.get(i).productivity().getNetProductivityGain()
                    > results.get(i - 1).productivity().getNetProductivityGain());
        }
    }

    @Test
    void cumulativeNetGainEqualsSumOfAnnual() {
        List<HistoricalYearResult> results = new HistoricalBackcastEngine().run();
        double sum = results.stream()
                .mapToDouble(r -> r.productivity().getNetProductivityGain())
                .sum();
        assertEquals(sum, results.get(results.size() - 1).cumulativeNetGainSince2020(),
                sum * 0.001);
    }

    @Test
    void strongCaptureRevenueExceedsModerate() {
        List<HistoricalYearResult> results = new HistoricalBackcastEngine().run();
        for (HistoricalYearResult r : results) {
            assertTrue(r.revenueStrongCapture().total() > r.revenueModerateCapture().total());
        }
    }

    @Test
    void year2024MatchesHistoricalGdp() {
        var record = HistoricalUSData2020_2026.forYear(2024);
        assertEquals(28_783_400_000_000.0, record.gdpNominal(), 1e9);
    }

    @Test
    void humanToAiRatioRemainsWellAboveOne() {
        List<HistoricalYearResult> results = new HistoricalBackcastEngine().run();
        for (HistoricalYearResult r : results) {
            assertTrue(r.productivity().getHumanToAiCostRatio() >= 7.0,
                    "Year " + r.inputs().year());
        }
    }
}
