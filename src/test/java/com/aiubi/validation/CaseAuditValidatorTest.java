package com.aiubi.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CaseAuditValidatorTest {

    @Test
    void allAuditsPass() throws Exception {
        CaseAuditValidator.AuditReport report = new CaseAuditValidator().run();
        for (CaseAuditValidator.AuditCheck check : report.checks()) {
            assertTrue(check.passed(), check.id() + ": " + check.description() + " — " + check.detail());
        }
        assertTrue(report.allPassed());
        assertEquals(12, report.checks().size());
    }
}
