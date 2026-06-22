package com.aiubi.justification;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConfidenceBandAnalyzerTest {

    @Test
    void lowBandStillPositive() {
        List<ConfidenceBandAnalyzer.BandResult> bands = new ConfidenceBandAnalyzer().analyze();
        assertEquals(3, bands.size());
        assertTrue(bands.get(0).netGain2024() > 500_000_000_000.0);
        assertTrue(bands.get(0).humanToAiRatio2024() > 4);
        assertTrue(bands.get(1).netGain2024() > bands.get(0).netGain2024());
        assertTrue(bands.get(2).netGain2024() > bands.get(1).netGain2024());
    }
}
