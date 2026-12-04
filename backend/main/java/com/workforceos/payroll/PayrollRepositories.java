package com.workforceos.payroll;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

interface PayrollProfileRepository extends JpaRepository<PayrollProfileEntity, UUID> {

    List<PayrollProfileEntity> findByOrganizationId(UUID organizationId);

    Optional<PayrollProfileEntity> findByOrganizationIdAndEmployeeId(UUID organizationId, UUID employeeId);
}

interface PayrollRunRepository extends JpaRepository<PayrollRunEntity, UUID> {

    List<PayrollRunEntity> findByOrganizationIdOrderByPeriodDesc(UUID organizationId);

    Optional<PayrollRunEntity> findByOrganizationIdAndPeriod(UUID organizationId, String period);
}

interface PayslipRepository extends JpaRepository<PayslipEntity, UUID> {

    List<PayslipEntity> findByPayrollRunIdOrderByEmployeeNameAsc(UUID payrollRunId);

    List<PayslipEntity> findByOrganizationIdAndEmployeeIdOrderByPeriodDesc(UUID organizationId, UUID employeeId);

    @Modifying
    @Query("delete from PayslipEntity p where p.payrollRunId = :runId")
    void deleteByPayrollRunId(UUID runId);
}
