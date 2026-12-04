package com.workforceos.payroll;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class PayrollCalculatorTests {

    private static PayrollProfile profile(String base, String allowance, String other, String tax) {
        return new PayrollProfile(UUID.randomUUID(), UUID.randomUUID(), "IDR", new BigDecimal(base),
                new BigDecimal(allowance), new BigDecimal(other), new BigDecimal(tax), new BigDecimal("1.5"),
                new BigDecimal("173"));
    }

    @Test
    void calculatesGrossDeductionsAndNetWithOvertime() {
        PayrollCalculator.Result result = PayrollCalculator.calculate(
                profile("8650000", "500000", "100000", "0.05"), 10);

        // hourly = 8,650,000 / 173 = 50,000; overtime = 10 x 50,000 x 1.5
        assertEquals(new BigDecimal("750000.00"), result.overtimePay());
        assertEquals(new BigDecimal("9900000.00"), result.grossPay());
        assertEquals(new BigDecimal("495000.00"), result.tax());
        assertEquals(new BigDecimal("595000.00"), result.totalDeductions());
        assertEquals(new BigDecimal("9305000.00"), result.netPay());
    }

    @Test
    void withoutOvertimeOrTaxNetEqualsBasePlusAllowance() {
        PayrollCalculator.Result result = PayrollCalculator.calculate(profile("5000000", "250000", "0", "0"), 0);

        assertEquals(new BigDecimal("0.00"), result.overtimePay());
        assertEquals(new BigDecimal("5250000.00"), result.netPay());
    }

    @Test
    void roundsMoneyHalfUpToTwoDecimals() {
        PayrollCalculator.Result result = PayrollCalculator.calculate(profile("1000", "0", "0", "0"), 1);

        // hourly = 1000 / 173 = 5.7803...; x 1.5 = 8.6705... -> 8.67
        assertEquals(new BigDecimal("8.67"), result.overtimePay());
    }
}
