package com.aiubi.simulation;

import com.aiubi.data.USBaseline2024;
import com.aiubi.model.AIDynamics;
import com.aiubi.model.TaxPolicy;
import com.aiubi.model.UBIPolicy;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Simulation scenario configuration.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Scenario {

    private String name;
    private String description;
    private int startYear = USBaseline2024.BASE_YEAR;
    private int horizonYears = USBaseline2024.DEFAULT_HORIZON_YEARS;
    private AIDynamics aiDynamics = new AIDynamics();
    private TaxPolicy taxPolicy = new TaxPolicy();
    private UBIPolicy ubiPolicy = new UBIPolicy();

    public Scenario() {}

    public Scenario(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getStartYear() {
        return startYear;
    }

    public void setStartYear(int startYear) {
        this.startYear = startYear;
    }

    public int getHorizonYears() {
        return horizonYears;
    }

    public void setHorizonYears(int horizonYears) {
        this.horizonYears = horizonYears;
    }

    public AIDynamics getAiDynamics() {
        return aiDynamics;
    }

    public void setAiDynamics(AIDynamics aiDynamics) {
        this.aiDynamics = aiDynamics;
    }

    public TaxPolicy getTaxPolicy() {
        return taxPolicy;
    }

    public void setTaxPolicy(TaxPolicy taxPolicy) {
        this.taxPolicy = taxPolicy;
    }

    public UBIPolicy getUbiPolicy() {
        return ubiPolicy;
    }

    public void setUbiPolicy(UBIPolicy ubiPolicy) {
        this.ubiPolicy = ubiPolicy;
    }
}
