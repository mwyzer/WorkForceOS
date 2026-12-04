package com.workforceos.payroll;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PayrollRun(
        UUID id,
        String period,
        PayrollRunStatus status,
        String createdBy,
        Instant calculatedAt,
        Instant finalizedAt,
        int payslipCount,
        BigDecimal totalNetPay) {
}
