package com.aiubi.model;

import com.aiubi.data.USBaseline2024;

/**
 * US population with growth dynamics.
 */
public class Population {

    private long total;
    private double growthRate;

    public Population() {
        this(USBaseline2024.POPULATION, USBaseline2024.POPULATION_GROWTH_RATE);
    }

    public Population(long total, double growthRate) {
        this.total = total;
        this.growthRate = growthRate;
    }

    public long getTotal() {
        return total;
    }

    public double getGrowthRate() {
        return growthRate;
    }

    public void setGrowthRate(double growthRate) {
        this.growthRate = growthRate;
    }

    public void advanceYear() {
        total = Math.round(total * (1.0 + growthRate));
    }

    public Population copy() {
        return new Population(total, growthRate);
    }
}
