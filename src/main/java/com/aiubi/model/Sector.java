package com.aiubi.model;

/**
 * Economic sector with output, employment, and AI attribution.
 */
public class Sector {

    public enum Type {
        AGRICULTURE,
        MANUFACTURING,
        SERVICES,
        KNOWLEDGE,
        PUBLIC
    }

    private final Type type;
    private double output;
    private double employment; // FTEs in millions
    private final double aiAttribution;
    private double productivityMultiplier;
    private double aiSurplus;

    public Sector(Type type, double output, double employment, double aiAttribution) {
        this.type = type;
        this.output = output;
        this.employment = employment;
        this.aiAttribution = aiAttribution;
        this.productivityMultiplier = 1.0;
        this.aiSurplus = 0.0;
    }

    public Type getType() {
        return type;
    }

    public double getOutput() {
        return output;
    }

    public void setOutput(double output) {
        this.output = output;
    }

    public double getEmployment() {
        return employment;
    }

    public void setEmployment(double employment) {
        this.employment = employment;
    }

    public double getAiAttribution() {
        return aiAttribution;
    }

    public double getProductivityMultiplier() {
        return productivityMultiplier;
    }

    public void setProductivityMultiplier(double productivityMultiplier) {
        this.productivityMultiplier = productivityMultiplier;
    }

    public double getAiSurplus() {
        return aiSurplus;
    }

    public void setAiSurplus(double aiSurplus) {
        this.aiSurplus = aiSurplus;
    }

    public Sector copy() {
        Sector copy = new Sector(type, output, employment, aiAttribution);
        copy.productivityMultiplier = productivityMultiplier;
        copy.aiSurplus = aiSurplus;
        return copy;
    }
}
