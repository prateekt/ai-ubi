package com.aiubi.model;

import com.aiubi.data.USBaseline2024;

/**
 * Tracks AI-era wealth concentration: top tech fortunes, AI-attributed household wealth,
 * and trillionaire-scale capital accumulation.
 *
 * <p>The "trillionaire benchmark": if individual AI founders can accumulate ~$1T net worth,
 * then funding $500/month UBI (~$2T/yr for the US) is mathematically modest — roughly
 * one year of appreciation across the top AI fortune cohort.
 */
public class WealthConcentration {

  private double topAiFortuneStock;
  private double aiAttributedWealthStock;

  public WealthConcentration() {
    this.topAiFortuneStock = USBaseline2024.TOP_AI_FORTUNE_STOCK;
    this.aiAttributedWealthStock =
        USBaseline2024.estimatedAiAttributedWealth(USBaseline2024.GDP_NOMINAL, 0.22);
  }

  public double getTopAiFortuneStock() {
    return topAiFortuneStock;
  }

  public double getAiAttributedWealthStock() {
    return aiAttributedWealthStock;
  }

  /**
   * Advance wealth stocks given AI productivity growth and economy scale.
   *
   * @param gdp current nominal GDP
   * @param prodGrowth effective AI productivity growth rate
   * @param aiPenetration share of economy that is AI-mediated
   * @return annual appreciation of top AI fortunes (the "trillionaire flow")
   */
  public double advance(double gdp, double prodGrowth, double aiPenetration) {
    // Tech/AI fortunes grow faster than GDP (Musk, Nvidia trajectory), capped annually
    double fortuneGrowthRate = Math.min(
        USBaseline2024.MAX_FORTUNE_GROWTH_RATE,
        prodGrowth * USBaseline2024.WEALTH_GROWTH_MULTIPLIER + aiPenetration * 0.025);
    double fortuneAppreciation = topAiFortuneStock * fortuneGrowthRate;
    topAiFortuneStock *= (1.0 + fortuneGrowthRate);

    // AI-attributed share of national household wealth rises with penetration
    double targetAiWealth =
        USBaseline2024.estimatedAiAttributedWealth(gdp, aiPenetration);
    aiAttributedWealthStock += (targetAiWealth - aiAttributedWealthStock) * 0.35;
    aiAttributedWealthStock *= (1.0 + prodGrowth * 0.8);

    return fortuneAppreciation;
  }

  /** Number of "trillionaire equivalents" in the top AI fortune cohort. */
  public double trillionaireEquivalents() {
    return topAiFortuneStock / 1_000_000_000_000.0;
  }

  public WealthConcentration copy() {
    WealthConcentration copy = new WealthConcentration();
    copy.topAiFortuneStock = topAiFortuneStock;
    copy.aiAttributedWealthStock = aiAttributedWealthStock;
    return copy;
  }
}
