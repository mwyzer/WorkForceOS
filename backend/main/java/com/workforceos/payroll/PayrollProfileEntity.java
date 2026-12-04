package com.workforceos.payroll;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "payroll_profiles")
class PayrollProfileEntity {

    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "base_salary", nullable = false, precision = 14, scale = 2)
    private BigDecimal baseSalary;

    @Column(name = "fixed_allowance", nullable = false, precision = 14, scale = 2)
    private BigDecimal fixedAllowance;

    @Column(name = "other_deductions", nullable = false, precision = 14, scale = 2)
    private BigDecimal otherDeductions;

    @Column(name = "tax_rate", nullable = false, precision = 6, scale = 4)
    private BigDecimal taxRate;

    @Column(name = "overtime_multiplier", nullable = false, precision = 5, scale = 2)
    private BigDecimal overtimeMultiplier;

    @Column(name = "standard_monthly_hours", nullable = false, precision = 6, scale = 2)
    private BigDecimal standardMonthlyHours;

    protected PayrollProfileEntity() {
    }

    PayrollProfileEntity(UUID id, UUID organizationId, UUID employeeId) {
        this.id = id;
        this.organizationId = organizationId;
        this.employeeId = employeeId;
    }

    void apply(String currency, BigDecimal baseSalary, BigDecimal fixedAllowance, BigDecimal otherDeductions,
            BigDecimal taxRate, BigDecimal overtimeMultiplier, BigDecimal standardMonthlyHours) {
        this.currency = currency;
        this.baseSalary = baseSalary;
        this.fixedAllowance = fixedAllowance;
        this.otherDeductions = otherDeductions;
        this.taxRate = taxRate;
        this.overtimeMultiplier = overtimeMultiplier;
        this.standardMonthlyHours = standardMonthlyHours;
    }

    UUID organizationId() {
        return organizationId;
    }

    PayrollProfile toRecord() {
        return new PayrollProfile(id, employeeId, currency, baseSalary, fixedAllowance, otherDeductions, taxRate,
                overtimeMultiplier, standardMonthlyHours);
    }
}
