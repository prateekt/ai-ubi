package com.aiubi.model;

import com.aiubi.data.USBaseline2024;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WealthConcentrationTest {

    @Test
    void modestUbiCostsLessThanThreeTrillionaireFortunes() {
        double ubiCost = USBaseline2024.modestUbiAnnualCost();
        double topFortunes = USBaseline2024.TOP_AI_FORTUNE_STOCK;
        assertTrue(ubiCost < topFortunes,
                "$500/mo UBI should cost less than aggregate top AI fortunes");
    }

    @Test
    void fortunesGrowWithAiProductivity() {
        WealthConcentration wealth = new WealthConcentration();
        double initial = wealth.getTopAiFortuneStock();
        wealth.advance(USBaseline2024.GDP_NOMINAL, 0.05, 0.30);
        assertTrue(wealth.getTopAiFortuneStock() > initial);
        assertTrue(wealth.trillionaireEquivalents() >= 5.0);
    }
}
