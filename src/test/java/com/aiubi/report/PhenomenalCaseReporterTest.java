package com.aiubi.report;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class PhenomenalCaseReporterTest {

    @Test
    void generatesPhenomenalArtifacts() throws Exception {
        Path dir = Files.createTempDirectory("phenomenal-case");
        new PhenomenalCaseReporter().writeAll(dir);

        assertTrue(Files.exists(dir.resolve("index.html")));
        assertTrue(Files.exists(dir.resolve("faq.md")));
        assertTrue(Files.exists(dir.resolve("manifesto.md")));
        assertTrue(Files.exists(dir.resolve("timeline.md")));
        assertTrue(Files.exists(dir.resolve("comparison.md")));
        assertTrue(Files.exists(dir.resolve("chart-data.json")));

        String html = Files.readString(dir.resolve("index.html"));
        assertTrue(html.contains("Trillion</span> Question"));
        assertTrue(html.contains("audit checks passed"));
        assertTrue(html.contains("<svg"));

        String startHere = Files.readString(dir.resolve("START-HERE.md"));
        assertTrue(startHere.contains("index.html"));

        String chartData = Files.readString(dir.resolve("chart-data.json"));
        assertTrue(chartData.contains("\"historical\""));
        assertTrue(chartData.contains("\"funding_stack_2024\""));
    }
}
