package com.workforceos.payroll;

import java.math.BigDecimal;
import java.util.UUID;

public record PayrollProfile(
        UUID id,
        UUID employeeId,
        String currency,
        BigDecimal baseSalary,
        BigDecimal fixedAllowance,
        BigDecimal otherDeductions,
        BigDecimal taxRate,
        BigDecimal overtimeMultiplier,
        BigDecimal standardMonthlyHours) {
}
