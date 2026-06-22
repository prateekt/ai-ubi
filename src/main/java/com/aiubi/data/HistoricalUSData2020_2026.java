package com.aiubi.data;

import java.util.List;

/**
 * Year-by-year US historical inputs (2020–2026) with documented sources.
 *
 * <p>See {@code docs/historical-methodology.md} for full derivation of AI penetration
 * and displacement estimates.
 */
public final class HistoricalUSData2020_2026 {

    private HistoricalUSData2020_2026() {}

    public static final int START_YEAR = 2020;
    public static final int END_YEAR = 2026;

    /**
     * BEA nominal GDP (NIPA Table 1.1.5, gross domestic product, current dollars).
     * 2025–2026: CBO/BEA extrapolation labeled estimate/projection.
     */
    public static List<HistoricalYearRecord> records() {
        return List.of(
                new HistoricalYearRecord(
                        2020,
                        21_060_500_000_000.0,
                        331_501_080L,
                        0.575,
                        0.08,
                        1_800_000_000_000.0,
                        0.4,
                        0.09,
                        "actual",
                        "BEA GDP 2020; Census pop 2020; Forbes top-10 tech ~$1.8T; McKinsey AI adoption baseline"
                ),
                new HistoricalYearRecord(
                        2021,
                        23_315_100_000_000.0,
                        331_893_745L,
                        0.572,
                        0.10,
                        2_200_000_000_000.0,
                        0.6,
                        0.088,
                        "actual",
                        "BEA GDP 2021; Census pop 2021; Forbes; Stanford HAI AI Index 2022 corporate adoption"
                ),
                new HistoricalYearRecord(
                        2022,
                        25_462_700_000_000.0,
                        333_287_557L,
                        0.570,
                        0.12,
                        1_900_000_000_000.0,
                        0.8,
                        0.085,
                        "actual",
                        "BEA GDP 2022; Census pop 2022; Forbes (tech wealth drawdown); ChatGPT launch (Nov 2022)"
                ),
                new HistoricalYearRecord(
                        2023,
                        27_360_900_000_000.0,
                        334_914_895L,
                        0.568,
                        0.16,
                        3_200_000_000_000.0,
                        1.1,
                        0.082,
                        "actual",
                        "BEA GDP 2023; Census pop 2023; Bloomberg Billionaires AI rally; Stanford HAI 2024"
                ),
                new HistoricalYearRecord(
                        2024,
                        28_783_400_000_000.0,
                        334_914_895L,
                        0.570,
                        0.22,
                        5_500_000_000_000.0,
                        1.4,
                        0.078,
                        "actual",
                        "BEA GDP 2024 advance; Census; Bloomberg/Forbes top AI fortunes; McKinsey Gen AI economic potential"
                ),
                new HistoricalYearRecord(
                        2025,
                        29_850_000_000_000.0,
                        335_800_000L,
                        0.568,
                        0.28,
                        6_800_000_000_000.0,
                        1.8,
                        0.074,
                        "estimate",
                        "BEA Q4-2024/Q1-2025 extrapolation; Census projection; Bloomberg billionaire index trend; NVIDIA/Mag 7 cap gains"
                ),
                new HistoricalYearRecord(
                        2026,
                        30_950_000_000_000.0,
                        336_700_000L,
                        0.565,
                        0.34,
                        8_200_000_000_000.0,
                        2.2,
                        0.070,
                        "projection",
                        "CBO economic outlook extrapolation (Jun 2026); Census projection; AI cap-ex / wealth trajectory projection"
                )
        );
    }

    public static HistoricalYearRecord forYear(int year) {
        return records().stream()
                .filter(r -> r.year() == year)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No historical record for year: " + year));
    }
}
