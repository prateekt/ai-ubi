package com.aiubi.model;

import com.aiubi.data.USBaseline2024;

/**
 * Compares AI-attributed economic output to the human labor cost of producing
 * equivalent work — the core "AI vs humans" productivity surplus metric.
 *
 * <p>Framing:
 * <ul>
 *   <li>{@link #aiOutputValue} — dollar value of goods/services AI produces</li>
 *   <li>{@link #humanLaborCostEquivalent} — wages + benefits to pay humans for the same work</li>
 *   <li>{@link #aiOperatingCost} — compute, energy, maintenance to run AI</li>
 *   <li>{@link #netProductivityGain} — human cost minus AI cost (the economic surplus)</li>
 * </ul>
 */
public class AIProductivityMetrics {

    private final double aiOutputValue;
    private final double humanLaborCostEquivalent;
    private final double aiOperatingCost;
    private final double netProductivityGain;
    private final double humanToAiCostRatio;
    private final double reallocatableSurplus;
    private final double displacedWorkerCost;

    public AIProductivityMetrics(
            double aiOutputValue,
            double humanLaborCostEquivalent,
            double aiOperatingCost,
            double netProductivityGain,
            double humanToAiCostRatio,
            double reallocatableSurplus,
            double displacedWorkerCost) {
        this.aiOutputValue = aiOutputValue;
        this.humanLaborCostEquivalent = humanLaborCostEquivalent;
        this.aiOperatingCost = aiOperatingCost;
        this.netProductivityGain = netProductivityGain;
        this.humanToAiCostRatio = humanToAiCostRatio;
        this.reallocatableSurplus = reallocatableSurplus;
        this.displacedWorkerCost = displacedWorkerCost;
    }

    public static AIProductivityMetrics compute(
            Economy economy,
            double aiPenetration,
            double displacementFteMillions,
            double avgWagePerFte,
            double captureRate) {
        return computeWithOperatingCostRatio(
                economy, aiPenetration, displacementFteMillions, avgWagePerFte,
                captureRate, USBaseline2024.AI_OPERATING_COST_RATIO);
    }

    public static AIProductivityMetrics computeWithOperatingCostRatio(
            Economy economy,
            double aiPenetration,
            double displacementFteMillions,
            double avgWagePerFte,
            double captureRate,
            double aiOperatingCostRatio) {

        double aiOutputValue = 0.0;
        double humanLaborFromOutput = 0.0;

        for (Sector sector : economy.getSectorList()) {
            double sectorAiOutput = sector.getOutput() * sector.getAiAttribution() * aiPenetration;
            aiOutputValue += sectorAiOutput;

            double sectorLaborIntensity = laborIntensityFor(sector.getType());
            double loadedLaborRate = sectorLaborIntensity
                    * (1.0 + USBaseline2024.LABOR_BENEFITS_OVERHEAD);
            humanLaborFromOutput += sectorAiOutput * loadedLaborRate;
        }

        double displacedWorkerCost = displacementFteMillions * 1_000_000 * avgWagePerFte
                * (1.0 + USBaseline2024.LABOR_BENEFITS_OVERHEAD);

        double humanLaborCostEquivalent = humanLaborFromOutput + displacedWorkerCost * 0.5;

        double aiOperatingCost = aiOutputValue * aiOperatingCostRatio;

        double netProductivityGain = humanLaborCostEquivalent - aiOperatingCost;

        double humanToAiCostRatio = aiOperatingCost > 0
                ? humanLaborCostEquivalent / aiOperatingCost
                : 0.0;

        double reallocatableSurplus = netProductivityGain * captureRate;

        return new AIProductivityMetrics(
                aiOutputValue,
                humanLaborCostEquivalent,
                aiOperatingCost,
                netProductivityGain,
                humanToAiCostRatio,
                reallocatableSurplus,
                displacedWorkerCost);
    }

    private static double laborIntensityFor(Sector.Type type) {
        return switch (type) {
            case KNOWLEDGE -> 0.72;
            case SERVICES -> 0.65;
            case PUBLIC -> 0.60;
            case MANUFACTURING -> 0.45;
            case AGRICULTURE -> 0.38;
        };
    }

    public double getAiOutputValue() {
        return aiOutputValue;
    }

    public double getHumanLaborCostEquivalent() {
        return humanLaborCostEquivalent;
    }

    public double getAiOperatingCost() {
        return aiOperatingCost;
    }

    public double getNetProductivityGain() {
        return netProductivityGain;
    }

    public double getHumanToAiCostRatio() {
        return humanToAiCostRatio;
    }

    public double getReallocatableSurplus() {
        return reallocatableSurplus;
    }

    public double getDisplacedWorkerCost() {
        return displacedWorkerCost;
    }

    /** Share of GDP represented by AI-attributed output. */
    public double aiShareOfGdp(double gdp) {
        return gdp > 0 ? aiOutputValue / gdp : 0.0;
    }
}
