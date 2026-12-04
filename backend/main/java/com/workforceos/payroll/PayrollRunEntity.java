package com.workforceos.payroll;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "payroll_runs")
class PayrollRunEntity {

    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(nullable = false, length = 7)
    private String period;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PayrollRunStatus status;

    @Column(name = "created_by", nullable = false)
    private String createdBy;

    @Column(name = "calculated_at", nullable = false)
    private Instant calculatedAt;

    @Column(name = "finalized_at")
    private Instant finalizedAt;

    protected PayrollRunEntity() {
    }

    PayrollRunEntity(UUID id, UUID organizationId, String period, String createdBy) {
        this.id = id;
        this.organizationId = organizationId;
        this.period = period;
        this.createdBy = createdBy;
        this.status = PayrollRunStatus.DRAFT;
        this.calculatedAt = Instant.now();
    }

    UUID getId() {
        return id;
    }

    UUID organizationId() {
        return organizationId;
    }

    String period() {
        return period;
    }

    PayrollRunStatus status() {
        return status;
    }

    void recalculated() {
        this.calculatedAt = Instant.now();
    }

    void finalizeRun() {
        this.status = PayrollRunStatus.FINALIZED;
        this.finalizedAt = Instant.now();
    }

    PayrollRun toRecord(int payslipCount, java.math.BigDecimal totalNetPay) {
        return new PayrollRun(id, period, status, createdBy, calculatedAt, finalizedAt, payslipCount, totalNetPay);
    }
}
