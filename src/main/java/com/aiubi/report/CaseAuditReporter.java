package com.aiubi.report;

import com.aiubi.validation.CaseAuditValidator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/**
 * Writes the internal audit report — all checks must pass before the case is published.
 */
public class CaseAuditReporter {

    public void write(Path outputPath) throws Exception {
        CaseAuditValidator.AuditReport report = new CaseAuditValidator().run();
        Files.createDirectories(outputPath.getParent());
        Files.writeString(outputPath, buildMarkdown(report));
    }

    private String buildMarkdown(CaseAuditValidator.AuditReport report) {
        StringBuilder sb = new StringBuilder();
        sb.append("# Case Audit Report\n\n");
        sb.append("Internal consistency checks for the AI-UBI public case. ");
        sb.append("**All checks must pass** before citing headline numbers externally.\n\n");

        sb.append(String.format(Locale.US,
                "## Summary: %d / %d passed — **%s**\n\n",
                report.passed(), report.checks().size(),
                report.allPassed() ? "AUDIT PASSED" : "AUDIT FAILED"));

        sb.append("| ID | Check | Status | Detail |\n");
        sb.append("|----|-------|--------|--------|\n");
        for (var c : report.checks()) {
            sb.append(String.format(Locale.US,
                    "| %s | %s | %s | %s |\n",
                    c.id(), c.description(), c.passed() ? "PASS" : "**FAIL**", c.detail()));
        }

        sb.append("\n## What these checks guarantee\n\n");
        sb.append("1. **Arithmetic integrity** — cumulative gains, affordability indices, GDP anchors\n");
        sb.append("2. **Robustness floor** — human/AI ratio ≥ 5× even in pessimistic stress bands\n");
        sb.append("3. **Honest funding math** — 2024 productivity pool alone does NOT cover full $1k/mo UBI\n");
        sb.append("4. **Policy labeling** — strong-capture revenue is counterfactual, not observed receipts\n");
        sb.append("5. **Scenario coherence** — Freedom Dividend sustainable; Concentration Failure is not\n");
        sb.append("6. **Revenue stack** — UBI funding requires wealth taxes, not just productivity savings\n\n");

        sb.append("## Epistemic classification\n\n");
        sb.append("| Status | Meaning | Example |\n");
        sb.append("|--------|---------|--------|\n");
        sb.append("| **ACTUAL** | Government/market data | BEA GDP 2024, Census population |\n");
        sb.append("| **ESTIMATE** | Cited model parameter | AI penetration rate, op-cost ratio |\n");
        sb.append("| **PROJECTION** | Extrapolated | 2025–2026 GDP, fortune trajectories |\n");
        sb.append("| **COUNTERFACTUAL** | Policy simulation | Strong-capture revenue, Freedom Dividend sustainability |\n\n");

        sb.append("See [evidence-standards.md](../docs/evidence-standards.md) for full standards.\n");

        return sb.toString();
    }
}
