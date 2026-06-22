package com.aiubi.validation;

/**
 * Epistemic status of a claim — every headline stat must be classified.
 */
public enum ClaimStatus {
    /** BEA, Census, Forbes/Bloomberg — government or market actuals. */
    ACTUAL,
    /** Calibrated model parameter with cited industry sources. */
    ESTIMATE,
    /** Extrapolated from trends (2025–2026 GDP, penetration). */
    PROJECTION,
    /** Policy simulation — not observed fiscal receipts. */
    COUNTERFACTUAL
}
