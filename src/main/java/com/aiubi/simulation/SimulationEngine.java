package com.aiubi.simulation;

import com.aiubi.model.AIProductivityMetrics;
import com.aiubi.model.AIDynamics;
import com.aiubi.model.Economy;
import com.aiubi.model.MacroState;
import com.aiubi.model.Sector;
import com.aiubi.model.TaxPolicy;
import com.aiubi.model.UBIPolicy;
import com.aiubi.model.WealthConcentration;

import java.util.ArrayList;
import java.util.List;

/**
 * Discrete-time macro simulation engine (annual steps).
 */
public class SimulationEngine {

    private final Scenario scenario;
    private final int horizonYears;

    public SimulationEngine(Scenario scenario) {
        this.scenario = scenario;
        this.horizonYears = scenario.getHorizonYears();
    }

    public List<MacroState> run() {
        List<MacroState> history = new ArrayList<>();
        MacroState state = new MacroState(scenario.getStartYear());

        AIDynamics ai = scenario.getAiDynamics().copy();
        TaxPolicy tax = scenario.getTaxPolicy().copy();
        UBIPolicy ubi = scenario.getUbiPolicy().copy();
        WealthConcentration wealth = new WealthConcentration();

        double prevGdp = state.getEconomy().getGdp();

        for (int t = 0; t < horizonYears; t++) {
            history.add(state.copy());

            double prodGrowth = ai.effectiveProductivityGrowth(t);
            double displacementRate = ai.getAutomationDisplacementRate();
            Economy economy = state.getEconomy();

            // AI penetration grows over time (S-curve): share of economy AI-mediated
            double penetration = 0.20 + 0.50 * (1.0 - Math.exp(-0.09 * t));
            double capitalRetention = 1.0 - economy.getLaborShareOfIncome() * 0.4;

            // 1. AI shock: productivity and displacement per sector
            double totalDisplacement = 0.0;
            for (Sector sector : economy.getSectorList()) {
                double sectorProdGrowth = prodGrowth * (0.5 + sector.getAiAttribution());
                sector.setProductivityMultiplier(sector.getProductivityMultiplier() * (1.0 + sectorProdGrowth));

                double newOutput = sector.getOutput() * (1.0 + sectorProdGrowth);
                sector.setOutput(newOutput);

                double displaced = sector.getEmployment() * displacementRate * sector.getAiAttribution();
                sector.setEmployment(Math.max(0.1, sector.getEmployment() - displaced));
                totalDisplacement += displaced;

                // AI surplus = AI-attributed output base × productivity × capital retention
                double aiAttributedBase = sector.getOutput() * sector.getAiAttribution() * penetration;
                double surplus = aiAttributedBase * prodGrowth * capitalRetention;
                sector.setAiSurplus(surplus);
            }
            state.setDisplacementFteMillions(totalDisplacement);
            economy.updateGdp();

            // 2. Labor market update
            state.getLaborMarket().update(
                    totalDisplacement,
                    economy.getTotalEmployment(),
                    economy,
                    state.getInflation().getInflationRate());

            // 3. Total AI surplus
            double totalAiSurplus = economy.getTotalAiSurplus();
            state.setTotalAiSurplus(totalAiSurplus);

            // 3b. Wealth concentration: trillionaire-scale fortune growth
            double fortuneAppreciation = wealth.advance(economy.getGdp(), prodGrowth, penetration);
            state.setTopAiFortuneStock(wealth.getTopAiFortuneStock());
            state.setTrillionaireEquivalents(wealth.trillionaireEquivalents());

            // 4. Revenue computation
            double avgWagePerFte = economy.getGdp() * economy.getLaborShareOfIncome()
                    / (economy.getTotalEmployment() * 1_000_000);
            TaxPolicy.RevenueBreakdown revenueBreakdown = tax.computeCapturableRevenue(
                    totalAiSurplus,
                    totalDisplacement,
                    avgWagePerFte,
                    economy.getGdp(),
                    ai.getAiSurplusCaptureRate(),
                    penetration,
                    fortuneAppreciation,
                    wealth.getAiAttributedWealthStock(),
                    wealth.getTopAiFortuneStock());
            state.setCapturableRevenue(revenueBreakdown.total());
            state.setRevenueBreakdown(revenueBreakdown);

            AIProductivityMetrics productivity = AIProductivityMetrics.compute(
                    economy, penetration, totalDisplacement, avgWagePerFte,
                    ai.getAiSurplusCaptureRate());
            state.setProductivityMetrics(productivity);

            // 5. Sovereign fund growth
            tax.growSovereignFund(prodGrowth, economy.getGdp());

            // 6. UBI outlay
            double ubiCost = ubi.computeAnnualCost(
                    state.getPopulation().getTotal(),
                    state.getInflation().getCpi());
            state.setUbiCost(ubiCost);

            // 7. Fiscal gap
            double fiscalGap = ubiCost - revenueBreakdown.total();
            state.setFiscalGap(fiscalGap);
            state.setPublicDebt(state.getPublicDebt() + Math.max(0, fiscalGap));

            // 8. UBI demand effect on unemployment
            double ubiFraction = ubiCost / economy.getGdp();
            state.getLaborMarket().applyUbiDemandEffect(ubiFraction);

            // 9. Inflation update
            double gdpGrowth = (economy.getGdp() - prevGdp) / prevGdp;
            state.getInflation().update(ubiFraction, displacementRate, gdpGrowth);
            prevGdp = economy.getGdp();

            // 10. Gini proxy: rises with automation, falls with UBI redistribution
            double giniChange = displacementRate * 0.005 - (ubiCost / economy.getGdp()) * 0.003;
            state.setGini(state.getGini() + giniChange);

            // Advance to next year
            state.setYear(state.getYear() + 1);
            state.getPopulation().advanceYear();
        }

        return history;
    }

    /**
     * Check if scenario is fiscally sustainable (gap <= 0) for all years after warmup.
     */
    public static boolean isSustainable(List<MacroState> history, int warmupYears) {
        for (int i = warmupYears; i < history.size(); i++) {
            if (history.get(i).getFiscalGap() > 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * True once revenue exceeds UBI cost, with no deficits in any subsequent year.
     * Allows a transition period while AI wealth scales (trillionaire cohort grows).
     */
    public static boolean isStableFromFirstSurplus(List<MacroState> history) {
        boolean hasUbi = history.stream().anyMatch(s -> s.getUbiCost() > 0);
        if (!hasUbi) {
            return true;
        }
        int first = firstSustainableYear(history);
        if (first < 0) {
            return false;
        }
        for (MacroState state : history) {
            if (state.getYear() >= first && state.getUbiCost() > 0 && state.getFiscalGap() > 0) {
                return false;
            }
        }
        return true;
    }

    public static int firstSustainableYear(List<MacroState> history) {
        for (MacroState state : history) {
            if (state.getFiscalGap() <= 0 && state.getUbiCost() > 0) {
                return state.getYear();
            }
        }
        return -1;
    }

    public static double cumulativeFiscalGap(List<MacroState> history) {
        return history.stream().mapToDouble(MacroState::getFiscalGap).filter(g -> g > 0).sum();
    }
}
