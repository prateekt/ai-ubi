package com.aiubi.data;

/**
 * Cited US macro and AI-adoption inputs for a single historical year (2020–2026).
 *
 * @param year calendar year
 * @param gdpNominal BEA nominal GDP (current dollars)
 * @param population US Census population estimate
 * @param laborShareOfIncome BLS / BEA labor share of national income
 * @param aiPenetration estimated share of GDP that is AI-mediated (see methodology doc)
 * @param topAiFortuneStock aggregate net worth of top AI-linked US billionaires ($)
 * @param displacementFteMillions estimated FTEs displaced by automation that year (millions)
 * @param aiOperatingCostRatio AI compute/energy cost as share of AI output (declining with scale)
 * @param dataVintage "actual" for BEA final accounts; "estimate" or "projection" otherwise
 * @param primarySources short citation string for this row
 */
public record HistoricalYearRecord(
        int year,
        double gdpNominal,
        long population,
        double laborShareOfIncome,
        double aiPenetration,
        double topAiFortuneStock,
        double displacementFteMillions,
        double aiOperatingCostRatio,
        String dataVintage,
        String primarySources
) {
    public boolean isActual() {
        return "actual".equalsIgnoreCase(dataVintage);
    }
}
