package com.workforceos.payroll;

import java.math.BigDecimal;

/**
 * Optional fields fall back to defaults: currency IDR, allowance/deductions 0, tax rate 0,
 * overtime multiplier 1.5, standard monthly hours 173.
 */
public record PayrollProfileRequest(
        String currency,
        BigDecimal baseSalary,
        BigDecimal fixedAllowance,
        BigDecimal otherDeductions,
        BigDecimal taxRate,
        BigDecimal overtimeMultiplier,
        BigDecimal standardMonthlyHours) {
}
