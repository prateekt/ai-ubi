package com.aiubi.model;

import com.aiubi.data.USBaseline2024;

/**
 * Full macroeconomic state vector for a single simulation timestep.
 */
public class MacroState {

    private int year;
    private Economy economy;
    private Population population;
    private LaborMarket laborMarket;
    private InflationModel inflation;
    private double gini;
    private double publicDebt;
    private double ubiCost;
    private double capturableRevenue;
    private double fiscalGap;
    private double displacementFteMillions;
    private double totalAiSurplus;
    private double topAiFortuneStock;
    private double trillionaireEquivalents;
    private TaxPolicy.RevenueBreakdown revenueBreakdown;
    private AIProductivityMetrics productivityMetrics;

    public MacroState() {
        this(USBaseline2024.BASE_YEAR);
    }

    public MacroState(int year) {
        this.year = year;
        this.economy = new Economy();
        this.population = new Population();
        this.laborMarket = new LaborMarket();
        this.inflation = new InflationModel();
        this.gini = USBaseline2024.BASELINE_GINI;
        this.publicDebt = USBaseline2024.GDP_NOMINAL * USBaseline2024.BASELINE_DEBT_TO_GDP;
        this.ubiCost = 0.0;
        this.capturableRevenue = 0.0;
        this.fiscalGap = 0.0;
        this.displacementFteMillions = 0.0;
        this.totalAiSurplus = 0.0;
        this.topAiFortuneStock = USBaseline2024.TOP_AI_FORTUNE_STOCK;
        this.trillionaireEquivalents = USBaseline2024.TOP_AI_FORTUNE_STOCK / 1_000_000_000_000.0;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public Economy getEconomy() {
        return economy;
    }

    public Population getPopulation() {
        return population;
    }

    public LaborMarket getLaborMarket() {
        return laborMarket;
    }

    public InflationModel getInflation() {
        return inflation;
    }

    public double getGini() {
        return gini;
    }

    public void setGini(double gini) {
        this.gini = Math.max(0.25, Math.min(0.70, gini));
    }

    public double getPublicDebt() {
        return publicDebt;
    }

    public void setPublicDebt(double publicDebt) {
        this.publicDebt = publicDebt;
    }

    public double getUbiCost() {
        return ubiCost;
    }

    public void setUbiCost(double ubiCost) {
        this.ubiCost = ubiCost;
    }

    public double getCapturableRevenue() {
        return capturableRevenue;
    }

    public void setCapturableRevenue(double capturableRevenue) {
        this.capturableRevenue = capturableRevenue;
    }

    public double getFiscalGap() {
        return fiscalGap;
    }

    public void setFiscalGap(double fiscalGap) {
        this.fiscalGap = fiscalGap;
    }

    public double getDisplacementFteMillions() {
        return displacementFteMillions;
    }

    public void setDisplacementFteMillions(double displacementFteMillions) {
        this.displacementFteMillions = displacementFteMillions;
    }

    public double getTotalAiSurplus() {
        return totalAiSurplus;
    }

    public void setTotalAiSurplus(double totalAiSurplus) {
        this.totalAiSurplus = totalAiSurplus;
    }

    public double getTopAiFortuneStock() {
        return topAiFortuneStock;
    }

    public void setTopAiFortuneStock(double topAiFortuneStock) {
        this.topAiFortuneStock = topAiFortuneStock;
    }

    public double getTrillionaireEquivalents() {
        return trillionaireEquivalents;
    }

    public void setTrillionaireEquivalents(double trillionaireEquivalents) {
        this.trillionaireEquivalents = trillionaireEquivalents;
    }

    public TaxPolicy.RevenueBreakdown getRevenueBreakdown() {
        return revenueBreakdown;
    }

    public void setRevenueBreakdown(TaxPolicy.RevenueBreakdown revenueBreakdown) {
        this.revenueBreakdown = revenueBreakdown;
    }

    public AIProductivityMetrics getProductivityMetrics() {
        return productivityMetrics;
    }

    public void setProductivityMetrics(AIProductivityMetrics productivityMetrics) {
        this.productivityMetrics = productivityMetrics;
    }

    public double getDebtToGdp() {
        double gdp = economy.getGdp();
        return gdp > 0 ? publicDebt / gdp : 0.0;
    }

    public MacroState copy() {
        MacroState copy = new MacroState(year);
        copy.economy = economy.copy();
        copy.population = population.copy();
        copy.laborMarket = laborMarket.copy();
        copy.inflation = inflation.copy();
        copy.gini = gini;
        copy.publicDebt = publicDebt;
        copy.ubiCost = ubiCost;
        copy.capturableRevenue = capturableRevenue;
        copy.fiscalGap = fiscalGap;
        copy.displacementFteMillions = displacementFteMillions;
        copy.totalAiSurplus = totalAiSurplus;
        copy.topAiFortuneStock = topAiFortuneStock;
        copy.trillionaireEquivalents = trillionaireEquivalents;
        copy.revenueBreakdown = revenueBreakdown;
        copy.productivityMetrics = productivityMetrics;
        return copy;
    }
}
