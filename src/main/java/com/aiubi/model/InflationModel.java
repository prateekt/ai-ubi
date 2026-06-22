package com.aiubi.model;

import com.aiubi.data.USBaseline2024;

/**
 * Simplified inflation model with demand-pull and supply-shock components.
 */
public class InflationModel {

    private double cpi;
    private double inflationRate;

    public InflationModel() {
        this.cpi = 100.0;
        this.inflationRate = USBaseline2024.BASELINE_INFLATION_RATE;
    }

    public double getCpi() {
        return cpi;
    }

    public double getInflationRate() {
        return inflationRate;
    }

    public void setInflationRate(double inflationRate) {
        this.inflationRate = inflationRate;
    }

    /**
     * Update inflation given UBI demand and labor displacement supply shock.
     */
    public void update(double ubiCostFractionOfGdp, double displacementRate, double gdpGrowth) {
        double demandPull = ubiCostFractionOfGdp * 0.4;
        double supplyShock = displacementRate * 0.2;
        double growthDampening = -gdpGrowth * 0.1;

        inflationRate = USBaseline2024.BASELINE_INFLATION_RATE
                + demandPull
                + supplyShock
                + growthDampening;

        inflationRate = Math.max(-0.01, Math.min(0.15, inflationRate));
        cpi *= (1.0 + inflationRate);
    }

    public void advanceYear() {
        // CPI already updated in update()
    }

    public InflationModel copy() {
        InflationModel copy = new InflationModel();
        copy.cpi = cpi;
        copy.inflationRate = inflationRate;
        return copy;
    }
}
