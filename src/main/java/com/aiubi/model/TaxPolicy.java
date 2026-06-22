package com.aiubi.model;

/**
 * Tax and revenue capture policy levers.
 */
public class TaxPolicy {

    private double aiSurplusTaxRate;
    private double displacementLevyRate;
    private double windfallTaxRate;
    private double backstopTaxRate;
    private double publicOwnershipShare;
    private double fundDividendRate;
    private double sovereignFundValue;
    private double annualAiWealthTaxRate;
    private double wealthWindfallTaxRate;
    private double topFortuneStockTaxRate;

    public TaxPolicy() {
        this(0.25, 0.05, 0.10, 0.0, 0.0, 0.04, 0.0, 0.02, 0.25, 0.0);
    }

    public TaxPolicy(double aiSurplusTaxRate, double displacementLevyRate,
                     double windfallTaxRate, double backstopTaxRate,
                     double publicOwnershipShare, double fundDividendRate,
                     double sovereignFundValue, double annualAiWealthTaxRate,
                     double wealthWindfallTaxRate, double topFortuneStockTaxRate) {
        this.aiSurplusTaxRate = aiSurplusTaxRate;
        this.displacementLevyRate = displacementLevyRate;
        this.windfallTaxRate = windfallTaxRate;
        this.backstopTaxRate = backstopTaxRate;
        this.publicOwnershipShare = publicOwnershipShare;
        this.fundDividendRate = fundDividendRate;
        this.sovereignFundValue = sovereignFundValue;
        this.annualAiWealthTaxRate = annualAiWealthTaxRate;
        this.wealthWindfallTaxRate = wealthWindfallTaxRate;
        this.topFortuneStockTaxRate = topFortuneStockTaxRate;
    }

    public double getAiSurplusTaxRate() {
        return aiSurplusTaxRate;
    }

    public void setAiSurplusTaxRate(double aiSurplusTaxRate) {
        this.aiSurplusTaxRate = aiSurplusTaxRate;
    }

    public double getDisplacementLevyRate() {
        return displacementLevyRate;
    }

    public void setDisplacementLevyRate(double displacementLevyRate) {
        this.displacementLevyRate = displacementLevyRate;
    }

    public double getWindfallTaxRate() {
        return windfallTaxRate;
    }

    public void setWindfallTaxRate(double windfallTaxRate) {
        this.windfallTaxRate = windfallTaxRate;
    }

    public double getBackstopTaxRate() {
        return backstopTaxRate;
    }

    public void setBackstopTaxRate(double backstopTaxRate) {
        this.backstopTaxRate = backstopTaxRate;
    }

    public double getPublicOwnershipShare() {
        return publicOwnershipShare;
    }

    public void setPublicOwnershipShare(double publicOwnershipShare) {
        this.publicOwnershipShare = publicOwnershipShare;
    }

    public double getFundDividendRate() {
        return fundDividendRate;
    }

    public void setFundDividendRate(double fundDividendRate) {
        this.fundDividendRate = fundDividendRate;
    }

    public double getSovereignFundValue() {
        return sovereignFundValue;
    }

    public void setSovereignFundValue(double sovereignFundValue) {
        this.sovereignFundValue = sovereignFundValue;
    }

    public double getAnnualAiWealthTaxRate() {
        return annualAiWealthTaxRate;
    }

    public void setAnnualAiWealthTaxRate(double annualAiWealthTaxRate) {
        this.annualAiWealthTaxRate = annualAiWealthTaxRate;
    }

    public double getWealthWindfallTaxRate() {
        return wealthWindfallTaxRate;
    }

    public void setWealthWindfallTaxRate(double wealthWindfallTaxRate) {
        this.wealthWindfallTaxRate = wealthWindfallTaxRate;
    }

    public double getTopFortuneStockTaxRate() {
        return topFortuneStockTaxRate;
    }

    public void setTopFortuneStockTaxRate(double topFortuneStockTaxRate) {
        this.topFortuneStockTaxRate = topFortuneStockTaxRate;
    }

    public record RevenueBreakdown(
            double aiGdpDividend,
            double aiWealthTax,
            double fortuneWindfallTax,
            double fortuneStockTax,
            double flowSurplusTax,
            double displacementLevy,
            double fundDividends,
            double backstop,
            double total
    ) {}

    /**
     * Compute total capturable revenue from AI surplus, wealth concentration, and policy levers.
     *
     * @param aiPenetration share of economy that is AI-mediated (0–1)
     * @param fortuneAppreciation annual gain in top AI fortune stock ($)
     * @param aiAttributedWealth AI-linked household wealth stock ($)
     */
    public RevenueBreakdown computeCapturableRevenue(
            double totalAiSurplus,
            double displacementFteMillions,
            double avgWagePerFte,
            double gdp,
            double aiSurplusCaptureRate,
            double aiPenetration,
            double fortuneAppreciation,
            double aiAttributedWealth,
            double topAiFortuneStock) {

        double capture = aiSurplusCaptureRate;

        // Tax on AI-attributed GDP flow (the "AI economy" royalty)
        double aiAttributedGdp = gdp * aiPenetration * com.aiubi.data.USBaseline2024.WEIGHTED_AI_ATTRIBUTION;
        double aiGdpDividend = aiAttributedGdp * aiSurplusTaxRate * capture;

        // Annual levy on AI-attributed household wealth stock
        double aiWealthTax = aiAttributedWealth * annualAiWealthTaxRate * capture;

        // Windfall tax on billionaire/trillionaire fortune appreciation
        double fortuneWindfallTax = fortuneAppreciation * wealthWindfallTaxRate * capture;

        // Annual levy on top AI fortune stock (the "tax the trillionaires" lever)
        double fortuneStockTax = topAiFortuneStock * topFortuneStockTaxRate * capture;

        // Flow surplus taxes (productivity gains)
        double flowSurplusTax = totalAiSurplus * (aiSurplusTaxRate + windfallTaxRate) * capture;
        double displacementLevy = displacementFteMillions * 1_000_000 * avgWagePerFte * displacementLevyRate;
        double fundDividends = sovereignFundValue * fundDividendRate;
        double backstop = gdp * backstopTaxRate;

        double total = aiGdpDividend + aiWealthTax + fortuneWindfallTax + fortuneStockTax
                + flowSurplusTax + displacementLevy + fundDividends + backstop;

        return new RevenueBreakdown(
                aiGdpDividend, aiWealthTax, fortuneWindfallTax, fortuneStockTax, flowSurplusTax,
                displacementLevy, fundDividends, backstop, total);
    }

    /** @deprecated use overload with wealth parameters */
    public double computeCapturableRevenue(double totalAiSurplus, double displacementFteMillions,
                                           double avgWagePerFte, double gdp, double aiSurplusCaptureRate,
                                           double aiPenetration) {
        return computeCapturableRevenue(totalAiSurplus, displacementFteMillions, avgWagePerFte,
                gdp, aiSurplusCaptureRate, aiPenetration, 0.0,
                com.aiubi.data.USBaseline2024.estimatedAiAttributedWealth(gdp, aiPenetration),
                com.aiubi.data.USBaseline2024.TOP_AI_FORTUNE_STOCK).total();
    }

    /**
     * Grow sovereign fund from public ownership of AI capital appreciation.
     */
    public void growSovereignFund(double aiCapitalGrowth, double gdp) {
        double newInvestment = gdp * aiCapitalGrowth * publicOwnershipShare;
        sovereignFundValue += newInvestment;
    }

    public TaxPolicy copy() {
        return new TaxPolicy(aiSurplusTaxRate, displacementLevyRate, windfallTaxRate,
                backstopTaxRate, publicOwnershipShare, fundDividendRate, sovereignFundValue,
                annualAiWealthTaxRate, wealthWindfallTaxRate, topFortuneStockTaxRate);
    }
}
