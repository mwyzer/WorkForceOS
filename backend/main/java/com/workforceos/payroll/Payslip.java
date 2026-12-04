package com.workforceos.payroll;

import java.math.BigDecimal;
import java.util.UUID;

public record Payslip(
        UUID id,
        UUID payrollRunId,
        UUID employeeId,
        String employeeNumber,
        String employeeName,
        String period,
        String currency,
        BigDecimal baseSalary,
        BigDecimal fixedAllowance,
        BigDecimal overtimeHours,
        BigDecimal overtimePay,
        BigDecimal grossPay,
        BigDecimal tax,
        BigDecimal otherDeductions,
        BigDecimal totalDeductions,
        BigDecimal netPay) {
}
