package com.aiubi.model;

import com.aiubi.data.USBaseline2024;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MacroStateTest {

    @Test
    void initializesWithBaselineYear() {
        MacroState state = new MacroState();
        assertEquals(USBaseline2024.BASE_YEAR, state.getYear());
    }

    @Test
    void debtToGdpComputedCorrectly() {
        MacroState state = new MacroState();
        state.setPublicDebt(USBaseline2024.GDP_NOMINAL);
        assertEquals(1.0, state.getDebtToGdp(), 0.01);
    }

    @Test
    void copyIsIndependent() {
        MacroState original = new MacroState();
        original.setGini(0.50);
        MacroState copy = original.copy();
        copy.setGini(0.55);
        assertEquals(0.50, original.getGini(), 0.001);
    }
}
