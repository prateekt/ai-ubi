package com.aiubi.model;

import com.aiubi.data.USBaseline2024;

/**
 * Labor market dynamics: unemployment, wage pressure, labor share.
 */
public class LaborMarket {

    private double unemploymentRate;
    private double wageGrowthRate;
    private double laborForceParticipation;

    public LaborMarket() {
        this.unemploymentRate = USBaseline2024.BASELINE_UNEMPLOYMENT_RATE;
        this.wageGrowthRate = 0.03;
        this.laborForceParticipation = USBaseline2024.LABOR_FORCE_PARTICIPATION;
    }

    public double getUnemploymentRate() {
        return unemploymentRate;
    }

    public void setUnemploymentRate(double unemploymentRate) {
        this.unemploymentRate = Math.max(0.02, Math.min(0.25, unemploymentRate));
    }

    public double getWageGrowthRate() {
        return wageGrowthRate;
    }

    public void setWageGrowthRate(double wageGrowthRate) {
        this.wageGrowthRate = wageGrowthRate;
    }

    public double getLaborForceParticipation() {
        return laborForceParticipation;
    }

    public void setLaborForceParticipation(double laborForceParticipation) {
        this.laborForceParticipation = Math.max(0.50, Math.min(0.75, laborForceParticipation));
    }

    /**
     * Update labor market given displacement and economy state.
     */
    public void update(double displacementFteMillions, double totalEmploymentMillions,
                       Economy economy, double inflationRate) {
        // Displacement increases unemployment (Beveridge-curve-lite)
        double displacementRate = displacementFteMillions / Math.max(totalEmploymentMillions, 1.0);
        unemploymentRate = Math.min(0.25, unemploymentRate + displacementRate * 0.6);

        // Wage growth falls with unemployment (Phillips-curve-lite)
        double naturalRate = 0.04;
        double phillipsEffect = -0.5 * (unemploymentRate - naturalRate);
        wageGrowthRate = 0.02 + phillipsEffect + inflationRate * 0.3;

        // Labor share declines with automation (capped decline per year)
        double laborShareDecline = displacementRate * 0.15;
        economy.setLaborShareOfIncome(economy.getLaborShareOfIncome() - laborShareDecline);

        // Partial unemployment recovery from UBI-enabled demand (handled externally)
    }

    /**
     * UBI consumption demand reduces unemployment slightly.
     */
    public void applyUbiDemandEffect(double ubiCostFractionOfGdp) {
        double demandBoost = ubiCostFractionOfGdp * 0.15;
        unemploymentRate = Math.max(0.02, unemploymentRate - demandBoost);
    }

    public LaborMarket copy() {
        LaborMarket copy = new LaborMarket();
        copy.unemploymentRate = unemploymentRate;
        copy.wageGrowthRate = wageGrowthRate;
        copy.laborForceParticipation = laborForceParticipation;
        return copy;
    }
}
