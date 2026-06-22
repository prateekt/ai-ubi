package com.aiubi.model;

/**
 * AI productivity and automation dynamics parameters.
 */
public class AIDynamics {

    private double productivityGrowthRate;
    private double automationDisplacementRate;
    private double aiSurplusCaptureRate;
    private double maturityFactor;

    public AIDynamics() {
        this(0.02, 0.01, 0.30, 0.0);
    }

    public AIDynamics(double productivityGrowthRate, double automationDisplacementRate,
                      double aiSurplusCaptureRate, double maturityFactor) {
        this.productivityGrowthRate = productivityGrowthRate;
        this.automationDisplacementRate = automationDisplacementRate;
        this.aiSurplusCaptureRate = aiSurplusCaptureRate;
        this.maturityFactor = maturityFactor;
    }

    public double getProductivityGrowthRate() {
        return productivityGrowthRate;
    }

    public void setProductivityGrowthRate(double productivityGrowthRate) {
        this.productivityGrowthRate = productivityGrowthRate;
    }

    public double getAutomationDisplacementRate() {
        return automationDisplacementRate;
    }

    public void setAutomationDisplacementRate(double automationDisplacementRate) {
        this.automationDisplacementRate = automationDisplacementRate;
    }

    public double getAiSurplusCaptureRate() {
        return aiSurplusCaptureRate;
    }

    public void setAiSurplusCaptureRate(double aiSurplusCaptureRate) {
        this.aiSurplusCaptureRate = aiSurplusCaptureRate;
    }

    public double getMaturityFactor() {
        return maturityFactor;
    }

    public void setMaturityFactor(double maturityFactor) {
        this.maturityFactor = maturityFactor;
    }

    /**
     * Effective productivity growth increases with AI maturity (S-curve lite).
     */
    public double effectiveProductivityGrowth(int yearIndex) {
        double maturityBoost = 1.0 + maturityFactor * (1.0 - Math.exp(-0.1 * yearIndex));
        return productivityGrowthRate * maturityBoost;
    }

    public AIDynamics copy() {
        return new AIDynamics(productivityGrowthRate, automationDisplacementRate,
                aiSurplusCaptureRate, maturityFactor);
    }
}
