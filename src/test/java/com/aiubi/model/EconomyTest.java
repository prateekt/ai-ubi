package com.aiubi.model;

import com.aiubi.data.USBaseline2024;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EconomyTest {

    @Test
    void gdpEqualsSumOfSectors() {
        Economy economy = new Economy();
        double sectorSum = economy.getSectorList().stream()
                .mapToDouble(Sector::getOutput)
                .sum();
        assertEquals(sectorSum, economy.getGdp(), economy.getGdp() * 0.01);
    }

    @Test
    void initializesNearBaselineGdp() {
        Economy economy = new Economy();
        assertEquals(USBaseline2024.GDP_NOMINAL, economy.getGdp(), USBaseline2024.GDP_NOMINAL * 0.02);
    }

    @Test
    void copyPreservesState() {
        Economy original = new Economy();
        original.setLaborShareOfIncome(0.50);
        Economy copy = original.copy();
        assertEquals(0.50, copy.getLaborShareOfIncome(), 0.001);
        assertEquals(original.getGdp(), copy.getGdp(), 1.0);
    }
}
