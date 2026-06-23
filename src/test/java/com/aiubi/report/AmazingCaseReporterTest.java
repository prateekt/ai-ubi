package com.aiubi.report;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class AmazingCaseReporterTest {

    @Test
    void generatesAllEntryPointArtifacts() throws Exception {
        Path dir = Files.createTempDirectory("amazing-case");
        new AmazingCaseReporter().writeAll(dir);

        assertTrue(Files.exists(dir.resolve("START-HERE.md")));
        assertTrue(Files.exists(dir.resolve("one-pager.md")));
        assertTrue(Files.exists(dir.resolve("pitch.md")));
        assertTrue(Files.exists(dir.resolve("headlines.json")));

        String startHere = Files.readString(dir.resolve("START-HERE.md"));
        assertTrue(startHere.contains("Five numbers"));
        assertTrue(startHere.contains("audit.md"));

        String json = Files.readString(dir.resolve("headlines.json"));
        assertTrue(json.contains("\"audit_status\": \"PASS\""));
        assertTrue(json.contains("250000"));
        assertTrue(json.contains("hero_stats"));
    }
}
