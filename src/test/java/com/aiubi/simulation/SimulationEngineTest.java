package com.aiubi.simulation;

import com.aiubi.model.MacroState;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SimulationEngineTest {

    @Test
    void runsBaselineScenarioFor30Years() throws Exception {
        ScenarioLoader loader = new ScenarioLoader();
        Scenario scenario = loader.load(Path.of("scenarios/baseline.json"));
        SimulationEngine engine = new SimulationEngine(scenario);
        List<MacroState> history = engine.run();
        assertEquals(30, history.size());
    }

    @Test
    void gdpGrowsUnderAiProductivity() throws Exception {
        ScenarioLoader loader = new ScenarioLoader();
        Scenario scenario = loader.load(Path.of("scenarios/modest-ubi.json"));
        SimulationEngine engine = new SimulationEngine(scenario);
        List<MacroState> history = engine.run();

        double initialGdp = history.get(0).getEconomy().getGdp();
        double finalGdp = history.get(history.size() - 1).getEconomy().getGdp();
        assertTrue(finalGdp > initialGdp);
    }

    @Test
    void populationGrowsOverHorizon() throws Exception {
        ScenarioLoader loader = new ScenarioLoader();
        Scenario scenario = loader.load(Path.of("scenarios/baseline.json"));
        SimulationEngine engine = new SimulationEngine(scenario);
        List<MacroState> history = engine.run();

        long initialPop = history.get(0).getPopulation().getTotal();
        long finalPop = history.get(history.size() - 1).getPopulation().getTotal();
        assertTrue(finalPop > initialPop);
    }

    @Test
    void concentrationFailureHasPositiveFiscalGap() throws Exception {
        ScenarioLoader loader = new ScenarioLoader();
        Scenario scenario = loader.load(Path.of("scenarios/concentration-failure.json"));
        SimulationEngine engine = new SimulationEngine(scenario);
        List<MacroState> history = engine.run();

        double avgGap = history.stream()
                .filter(s -> s.getUbiCost() > 0)
                .mapToDouble(MacroState::getFiscalGap)
                .average()
                .orElse(0);
        assertTrue(avgGap > 0);
    }
}
