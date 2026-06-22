package com.aiubi.model;

import com.aiubi.data.USBaseline2024;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Multi-sector economy with GDP aggregation.
 */
public class Economy {

    private final Map<Sector.Type, Sector> sectors = new EnumMap<>(Sector.Type.class);
    private double gdp;
    private double laborShareOfIncome;

    public Economy() {
        initializeFromBaseline();
    }

    /**
     * Build a sector-weighted economy scaled to a historical GDP level.
     */
    public static Economy fromHistoricalGdp(double gdpNominal, double laborShare) {
        Economy economy = new Economy();
        double scale = gdpNominal / economy.gdp;
        for (Sector sector : economy.getSectorList()) {
            sector.setOutput(sector.getOutput() * scale);
            sector.setEmployment(sector.getEmployment() * Math.pow(scale, 0.3));
        }
        economy.updateGdp();
        economy.setLaborShareOfIncome(laborShare);
        return economy;
    }

    private void initializeFromBaseline() {
        double gdp = USBaseline2024.GDP_NOMINAL;
        double totalEmployment = 161.0; // millions of FTEs (BLS approx)

        sectors.put(Sector.Type.AGRICULTURE, new Sector(
                Sector.Type.AGRICULTURE,
                gdp * USBaseline2024.SECTOR_SHARE_AGRICULTURE,
                totalEmployment * 0.02,
                USBaseline2024.AI_ATTRIBUTION_AGRICULTURE));

        sectors.put(Sector.Type.MANUFACTURING, new Sector(
                Sector.Type.MANUFACTURING,
                gdp * USBaseline2024.SECTOR_SHARE_MANUFACTURING,
                totalEmployment * 0.08,
                USBaseline2024.AI_ATTRIBUTION_MANUFACTURING));

        sectors.put(Sector.Type.SERVICES, new Sector(
                Sector.Type.SERVICES,
                gdp * USBaseline2024.SECTOR_SHARE_SERVICES,
                totalEmployment * 0.55,
                USBaseline2024.AI_ATTRIBUTION_SERVICES));

        sectors.put(Sector.Type.KNOWLEDGE, new Sector(
                Sector.Type.KNOWLEDGE,
                gdp * USBaseline2024.SECTOR_SHARE_KNOWLEDGE,
                totalEmployment * 0.25,
                USBaseline2024.AI_ATTRIBUTION_KNOWLEDGE));

        sectors.put(Sector.Type.PUBLIC, new Sector(
                Sector.Type.PUBLIC,
                gdp * USBaseline2024.SECTOR_SHARE_PUBLIC,
                totalEmployment * 0.10,
                USBaseline2024.AI_ATTRIBUTION_PUBLIC));

        this.gdp = computeGdp();
        this.laborShareOfIncome = USBaseline2024.LABOR_SHARE_OF_INCOME;
    }

    public Map<Sector.Type, Sector> getSectors() {
        return sectors;
    }

    public Sector getSector(Sector.Type type) {
        return sectors.get(type);
    }

    public List<Sector> getSectorList() {
        return new ArrayList<>(sectors.values());
    }

    public double getGdp() {
        return gdp;
    }

    public void updateGdp() {
        this.gdp = computeGdp();
    }

    private double computeGdp() {
        return sectors.values().stream().mapToDouble(Sector::getOutput).sum();
    }

    public double getLaborShareOfIncome() {
        return laborShareOfIncome;
    }

    public void setLaborShareOfIncome(double laborShareOfIncome) {
        this.laborShareOfIncome = Math.max(0.30, Math.min(0.70, laborShareOfIncome));
    }

    public double getTotalAiSurplus() {
        return sectors.values().stream().mapToDouble(Sector::getAiSurplus).sum();
    }

    /**
     * Estimate annual flow AI surplus for backcast years (productivity × capital retention).
     */
    public double computeFlowAiSurplus(double aiPenetration, double productivityGrowthRate) {
        double capitalRetention = 1.0 - laborShareOfIncome * 0.4;
        double total = 0.0;
        for (Sector sector : sectors.values()) {
            double aiBase = sector.getOutput() * sector.getAiAttribution() * aiPenetration;
            total += aiBase * productivityGrowthRate * capitalRetention;
        }
        return total;
    }

    public double getTotalEmployment() {
        return sectors.values().stream().mapToDouble(Sector::getEmployment).sum();
    }

    public Economy copy() {
        Economy copy = new Economy();
        copy.sectors.clear();
        for (Map.Entry<Sector.Type, Sector> entry : sectors.entrySet()) {
            copy.sectors.put(entry.getKey(), entry.getValue().copy());
        }
        copy.gdp = gdp;
        copy.laborShareOfIncome = laborShareOfIncome;
        return copy;
    }
}
