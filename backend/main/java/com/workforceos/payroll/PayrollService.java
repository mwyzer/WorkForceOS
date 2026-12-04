package com.workforceos.payroll;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.workforceos.event.DomainEvents;
import com.workforceos.event.EventPublisher;
import com.workforceos.event.EventTypes;
import com.workforceos.event.Payloads;
import com.workforceos.shared.CurrentUser;
import com.workforceos.shared.TenantScope;
import com.workforceos.shared.ValidationUtils;
import com.workforceos.workforce.Employee;
import com.workforceos.workforce.EmployeeService;
import com.workforceos.workforce.OvertimeRequestService;

@Service
public class PayrollService {

    static final String DEFAULT_CURRENCY = "IDR";
    static final BigDecimal DEFAULT_OVERTIME_MULTIPLIER = new BigDecimal("1.5");
    static final BigDecimal DEFAULT_STANDARD_HOURS = new BigDecimal("173");

    private final PayrollProfileRepository profileRepository;
    private final PayrollRunRepository runRepository;
    private final PayslipRepository payslipRepository;
    private final EmployeeService employeeService;
    private final OvertimeRequestService overtimeRequestService;
    private final EventPublisher eventPublisher;
    private final CurrentUser currentUser;

    public PayrollService(PayrollProfileRepository profileRepository, PayrollRunRepository runRepository,
            PayslipRepository payslipRepository, EmployeeService employeeService,
            OvertimeRequestService overtimeRequestService, EventPublisher eventPublisher, CurrentUser currentUser) {
        this.profileRepository = profileRepository;
        this.runRepository = runRepository;
        this.payslipRepository = payslipRepository;
        this.employeeService = employeeService;
        this.overtimeRequestService = overtimeRequestService;
        this.eventPublisher = eventPublisher;
        this.currentUser = currentUser;
    }

    // ---- Profiles -------------------------------------------------------------------------

    public List<PayrollProfile> findProfiles() {
        currentUser.requireAdmin();
        return profileRepository.findByOrganizationId(TenantScope.require()).stream()
                .map(PayrollProfileEntity::toRecord)
                .toList();
    }

    @Transactional
    public PayrollProfile saveProfile(UUID employeeId, PayrollProfileRequest request) {
        currentUser.requireAdmin();
        UUID tenantId = TenantScope.require();
        employeeService.findById(employeeId); // 404 when the employee is outside this tenant
        if (request == null || request.baseSalary() == null) {
            throw badRequest("Base salary is required");
        }
        BigDecimal taxRate = orDefault(request.taxRate(), BigDecimal.ZERO);
        BigDecimal multiplier = orDefault(request.overtimeMultiplier(), DEFAULT_OVERTIME_MULTIPLIER);
        BigDecimal hours = orDefault(request.standardMonthlyHours(), DEFAULT_STANDARD_HOURS);
        BigDecimal allowance = orDefault(request.fixedAllowance(), BigDecimal.ZERO);
        BigDecimal deductions = orDefault(request.otherDeductions(), BigDecimal.ZERO);
        String currency = ValidationUtils.isBlank(request.currency())
                ? DEFAULT_CURRENCY : request.currency().trim().toUpperCase();

        requireNonNegative(request.baseSalary(), "Base salary");
        requireNonNegative(allowance, "Fixed allowance");
        requireNonNegative(deductions, "Other deductions");
        requireNonNegative(multiplier, "Overtime multiplier");
        if (taxRate.signum() < 0 || taxRate.compareTo(BigDecimal.ONE) > 0) {
            throw badRequest("Tax rate must be between 0 and 1 (e.g. 0.05 for 5%)");
        }
        if (hours.signum() <= 0) {
            throw badRequest("Standard monthly hours must be greater than zero");
        }
        if (currency.length() != 3) {
            throw badRequest("Currency must be a 3-letter ISO code");
        }

        PayrollProfileEntity entity = profileRepository.findByOrganizationIdAndEmployeeId(tenantId, employeeId)
                .orElseGet(() -> new PayrollProfileEntity(UUID.randomUUID(), tenantId, employeeId));
        entity.apply(currency, request.baseSalary(), allowance, deductions, taxRate, multiplier, hours);
        return profileRepository.save(entity).toRecord();
    }

    // ---- Runs -----------------------------------------------------------------------------

    public List<PayrollRun> findRuns() {
        currentUser.requireAdmin();
        return runRepository.findByOrganizationIdOrderByPeriodDesc(TenantScope.require()).stream()
                .map(this::toRun)
                .toList();
    }

    public PayrollRun findRun(UUID id) {
        return toRun(requireRun(id));
    }

    /**
     * Calculates (or recalculates, while still DRAFT) the payroll for a period. Every active employee
     * with a payroll profile receives one payslip; approved overtime inside the period is paid.
     */
    @Transactional
    public PayrollRun calculate(PayrollRunRequest request) {
        currentUser.requireAdmin();
        YearMonth period = parsePeriod(request == null ? null : request.period());
        UUID tenantId = TenantScope.require();

        PayrollRunEntity run = runRepository.findByOrganizationIdAndPeriod(tenantId, period.toString())
                .orElse(null);
        if (run == null) {
            run = new PayrollRunEntity(UUID.randomUUID(), tenantId, period.toString(), actor());
        } else if (run.status() == PayrollRunStatus.FINALIZED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Payroll for " + period + " is already finalized");
        } else {
            payslipRepository.deleteByPayrollRunId(run.getId());
            run.recalculated();
        }
        runRepository.save(run);

        LocalDate from = period.atDay(1);
        LocalDate to = period.atEndOfMonth();
        Map<UUID, Double> overtime = overtimeRequestService.approvedHoursByEmployee(from, to);
        Map<UUID, PayrollProfile> profiles = findProfiles().stream()
                .collect(java.util.stream.Collectors.toMap(PayrollProfile::employeeId, p -> p));

        for (Employee employee : employeeService.findAll()) {
            PayrollProfile profile = profiles.get(employee.id());
            if (!employee.active() || profile == null) {
                continue;
            }
            PayrollCalculator.Result result = PayrollCalculator.calculate(profile,
                    overtime.getOrDefault(employee.id(), 0.0));
            payslipRepository.save(new PayslipEntity(UUID.randomUUID(), tenantId, run.getId(), employee.id(),
                    employee.employeeNumber(), employee.firstName() + " " + employee.lastName(),
                    period.toString(), profile.currency(), result));
        }
        return toRun(run);
    }

    @Transactional
    public PayrollRun finalizeRun(UUID id) {
        PayrollRunEntity run = requireRun(id);
        if (run.status() != PayrollRunStatus.DRAFT) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only DRAFT payroll runs can be finalized");
        }
        run.finalizeRun();
        runRepository.save(run);
        PayrollRun finalized = toRun(run);
        eventPublisher.publish(DomainEvents.of(EventTypes.PAYROLL_FINALIZED, TenantScope.require(), "PayrollRun",
                finalized.id(), actor(),
                Payloads.json(Map.of(
                        "period", finalized.period(),
                        "payslipCount", String.valueOf(finalized.payslipCount()),
                        "totalNetPay", finalized.totalNetPay().toPlainString()))));
        return finalized;
    }

    @Transactional
    public void deleteRun(UUID id) {
        PayrollRunEntity run = requireRun(id);
        if (run.status() != PayrollRunStatus.DRAFT) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Finalized payroll runs cannot be deleted");
        }
        payslipRepository.deleteByPayrollRunId(run.getId());
        runRepository.delete(run);
    }

    // ---- Payslips -------------------------------------------------------------------------

    public List<Payslip> findPayslips(UUID runId) {
        PayrollRunEntity run = requireRun(runId);
        return payslipRepository.findByPayrollRunIdOrderByEmployeeNameAsc(run.getId()).stream()
                .map(PayslipEntity::toRecord)
                .toList();
    }

    public List<Payslip> findPayslipsForEmployee(UUID employeeId) {
        currentUser.requireAdmin();
        return payslipRepository.findByOrganizationIdAndEmployeeIdOrderByPeriodDesc(TenantScope.require(), employeeId)
                .stream()
                .map(PayslipEntity::toRecord)
                .toList();
    }

    public Payslip findPayslip(UUID id) {
        currentUser.requireAdmin();
        PayslipEntity payslip = payslipRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payslip not found"));
        TenantScope.assertAccess(payslip.organizationId());
        return payslip.toRecord();
    }

    // ---- Helpers --------------------------------------------------------------------------

    private String actor() {
        String username = currentUser.username();
        return username == null ? "system" : username;
    }

    private PayrollRunEntity requireRun(UUID id) {
        currentUser.requireAdmin();
        PayrollRunEntity run = runRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payroll run not found"));
        TenantScope.assertAccess(run.organizationId());
        return run;
    }

    private PayrollRun toRun(PayrollRunEntity run) {
        List<PayslipEntity> payslips = payslipRepository.findByPayrollRunIdOrderByEmployeeNameAsc(run.getId());
        BigDecimal total = payslips.stream()
                .map(p -> p.toRecord().netPay())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return run.toRecord(payslips.size(), total);
    }

    static YearMonth parsePeriod(String value) {
        if (ValidationUtils.isBlank(value)) {
            throw badRequest("Period is required (YYYY-MM)");
        }
        try {
            return YearMonth.parse(value.trim());
        } catch (DateTimeParseException ex) {
            throw badRequest("Period must use the YYYY-MM format");
        }
    }

    private static BigDecimal orDefault(BigDecimal value, BigDecimal fallback) {
        return value == null ? fallback : value;
    }

    private static void requireNonNegative(BigDecimal value, String label) {
        if (value.signum() < 0) {
            throw badRequest(label + " cannot be negative");
        }
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
