package com.workforceos.payroll;

/** Period in {@code YYYY-MM} format, e.g. {@code 2026-11}. */
public record PayrollRunRequest(String period) {
}
