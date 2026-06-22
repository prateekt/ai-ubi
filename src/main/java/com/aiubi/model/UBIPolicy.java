package com.aiubi.model;

import com.aiubi.data.USBaseline2024;

/**
 * Universal Basic Income policy parameters.
 */
public class UBIPolicy {

    private double annualAmount;
    private double adminOverhead;
    private boolean indexToInflation;
    private double eligibilityRate;

    public UBIPolicy() {
        this(0.0, USBaseline2024.DEFAULT_ADMIN_OVERHEAD, true, 1.0);
    }

    public UBIPolicy(double annualAmount, double adminOverhead,
                     boolean indexToInflation, double eligibilityRate) {
        this.annualAmount = annualAmount;
        this.adminOverhead = adminOverhead;
        this.indexToInflation = indexToInflation;
        this.eligibilityRate = eligibilityRate;
    }

    public double getAnnualAmount() {
        return annualAmount;
    }

    public void setAnnualAmount(double annualAmount) {
        this.annualAmount = annualAmount;
    }

    public double getAdminOverhead() {
        return adminOverhead;
    }

    public void setAdminOverhead(double adminOverhead) {
        this.adminOverhead = adminOverhead;
    }

    public boolean isIndexToInflation() {
        return indexToInflation;
    }

    public void setIndexToInflation(boolean indexToInflation) {
        this.indexToInflation = indexToInflation;
    }

    public double getEligibilityRate() {
        return eligibilityRate;
    }

    public void setEligibilityRate(double eligibilityRate) {
        this.eligibilityRate = eligibilityRate;
    }

    /**
     * Compute annual UBI outlay for given population and CPI.
     */
    public double computeAnnualCost(long population, double cpiBase100) {
        if (annualAmount <= 0) {
            return 0.0;
        }
        double indexedAmount = annualAmount;
        if (indexToInflation) {
            indexedAmount = annualAmount * (cpiBase100 / 100.0);
        }
        double eligiblePop = population * eligibilityRate;
        return eligiblePop * indexedAmount * (1.0 + adminOverhead);
    }

    public UBIPolicy copy() {
        return new UBIPolicy(annualAmount, adminOverhead, indexToInflation, eligibilityRate);
    }
}
