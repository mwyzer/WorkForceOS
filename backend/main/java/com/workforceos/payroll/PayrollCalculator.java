package com.workforceos.payroll;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Pure payroll arithmetic for one employee and one period. All money is rounded HALF_UP to 2 decimals.
 *
 * <pre>
 * hourly rate   = base salary / standard monthly hours
 * overtime pay  = overtime hours x hourly rate x overtime multiplier
 * gross pay     = base salary + fixed allowance + overtime pay
 * tax           = gross pay x tax rate
 * deductions    = tax + other deductions
 * net pay       = gross pay - deductions
 * </pre>
 */
final class PayrollCalculator {

    private PayrollCalculator() {
    }

    record Result(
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

    static Result calculate(PayrollProfile profile, double overtimeHours) {
        BigDecimal base = money(profile.baseSalary());
        BigDecimal allowance = money(profile.fixedAllowance());
        BigDecimal hours = BigDecimal.valueOf(Math.max(0, overtimeHours)).setScale(2, RoundingMode.HALF_UP);

        BigDecimal hourlyRate = profile.baseSalary()
                .divide(profile.standardMonthlyHours(), 10, RoundingMode.HALF_UP);
        BigDecimal overtimePay = money(hours.multiply(hourlyRate).multiply(profile.overtimeMultiplier()));
        BigDecimal gross = base.add(allowance).add(overtimePay);
        BigDecimal tax = money(gross.multiply(profile.taxRate()));
        BigDecimal other = money(profile.otherDeductions());
        BigDecimal deductions = tax.add(other);
        BigDecimal net = gross.subtract(deductions);

        return new Result(base, allowance, hours, overtimePay, gross, tax, other, deductions, net);
    }

    private static BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
