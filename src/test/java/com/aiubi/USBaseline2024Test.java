package com.aiubi;

import com.aiubi.data.USBaseline2024;
import com.aiubi.model.Economy;
import com.aiubi.model.MacroState;
import com.aiubi.model.Population;
import com.aiubi.model.Sector;
import com.aiubi.simulation.Scenario;
import com.aiubi.simulation.ScenarioLoader;
import com.aiubi.simulation.SimulationEngine;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class USBaseline2024Test {

    @Test
    void populationIsPositive() {
        assertTrue(USBaseline2024.POPULATION > 300_000_000L);
    }

    @Test
    void gdpExceedsFederalReceipts() {
        assertTrue(USBaseline2024.GDP_NOMINAL > USBaseline2024.FEDERAL_RECEIPTS);
    }

    @Test
    void sectorSharesSumToOne() {
        double sum = USBaseline2024.SECTOR_SHARE_AGRICULTURE
                + USBaseline2024.SECTOR_SHARE_MANUFACTURING
                + USBaseline2024.SECTOR_SHARE_SERVICES
                + USBaseline2024.SECTOR_SHARE_KNOWLEDGE
                + USBaseline2024.SECTOR_SHARE_PUBLIC;
        assertEquals(1.0, sum, 0.01);
    }
}
