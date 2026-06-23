package com.aiubi.report;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class GreatCaseReporterTest {

    @Test
    void generatesGreatArtifacts() throws Exception {
        Path dir = Files.createTempDirectory("great-case");
        new GreatCaseReporter().writeAll(dir);

        assertTrue(Files.exists(dir.resolve("brief.html")));
        assertTrue(Files.exists(dir.resolve("executive-summary.md")));
        assertTrue(Files.exists(dir.resolve("slides.md")));
        assertTrue(Files.exists(dir.resolve("north-star.md")));

        String brief = Files.readString(dir.resolve("brief.html"));
        assertTrue(brief.contains("$250,000 AI Salary"));
        assertTrue(brief.contains("Copy pitch"));
        assertTrue(brief.contains("audit checks passed"));

        String index = Files.readString(dir.resolve("index.html"));
        assertTrue(index.contains("site-nav"));
        assertTrue(index.contains("brief.html"));

        String startHere = Files.readString(dir.resolve("START-HERE.md"));
        assertTrue(startHere.contains("brief.html"));
        assertTrue(startHere.contains("executive-summary.md"));
    }
}
