package com.workforceos.payroll;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "payslips")
class PayslipEntity {

    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "payroll_run_id", nullable = false)
    private UUID payrollRunId;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "employee_number", nullable = false)
    private String employeeNumber;

    @Column(name = "employee_name", nullable = false, length = 511)
    private String employeeName;

    @Column(nullable = false, length = 7)
    private String period;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "base_salary", nullable = false, precision = 14, scale = 2)
    private BigDecimal baseSalary;

    @Column(name = "fixed_allowance", nullable = false, precision = 14, scale = 2)
    private BigDecimal fixedAllowance;

    @Column(name = "overtime_hours", nullable = false, precision = 8, scale = 2)
    private BigDecimal overtimeHours;

    @Column(name = "overtime_pay", nullable = false, precision = 14, scale = 2)
    private BigDecimal overtimePay;

    @Column(name = "gross_pay", nullable = false, precision = 14, scale = 2)
    private BigDecimal grossPay;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal tax;

    @Column(name = "other_deductions", nullable = false, precision = 14, scale = 2)
    private BigDecimal otherDeductions;

    @Column(name = "total_deductions", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalDeductions;

    @Column(name = "net_pay", nullable = false, precision = 14, scale = 2)
    private BigDecimal netPay;

    protected PayslipEntity() {
    }

    PayslipEntity(UUID id, UUID organizationId, UUID payrollRunId, UUID employeeId, String employeeNumber,
            String employeeName, String period, String currency, PayrollCalculator.Result result) {
        this.id = id;
        this.organizationId = organizationId;
        this.payrollRunId = payrollRunId;
        this.employeeId = employeeId;
        this.employeeNumber = employeeNumber;
        this.employeeName = employeeName;
        this.period = period;
        this.currency = currency;
        this.baseSalary = result.baseSalary();
        this.fixedAllowance = result.fixedAllowance();
        this.overtimeHours = result.overtimeHours();
        this.overtimePay = result.overtimePay();
        this.grossPay = result.grossPay();
        this.tax = result.tax();
        this.otherDeductions = result.otherDeductions();
        this.totalDeductions = result.totalDeductions();
        this.netPay = result.netPay();
    }

    UUID organizationId() {
        return organizationId;
    }

    Payslip toRecord() {
        return new Payslip(id, payrollRunId, employeeId, employeeNumber, employeeName, period, currency, baseSalary,
                fixedAllowance, overtimeHours, overtimePay, grossPay, tax, otherDeductions, totalDeductions, netPay);
    }
}
