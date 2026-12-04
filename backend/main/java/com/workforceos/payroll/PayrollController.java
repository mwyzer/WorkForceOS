package com.workforceos.payroll;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/payroll")
public class PayrollController {

    private final PayrollService payrollService;

    public PayrollController(PayrollService payrollService) {
        this.payrollService = payrollService;
    }

    @GetMapping("/profiles")
    public List<PayrollProfile> findProfiles() {
        return payrollService.findProfiles();
    }

    @PutMapping("/profiles/{employeeId}")
    public PayrollProfile saveProfile(@PathVariable UUID employeeId, @RequestBody PayrollProfileRequest request) {
        return payrollService.saveProfile(employeeId, request);
    }

    @GetMapping("/runs")
    public List<PayrollRun> findRuns() {
        return payrollService.findRuns();
    }

    @PostMapping("/runs")
    public ResponseEntity<PayrollRun> calculate(@RequestBody PayrollRunRequest request) {
        PayrollRun run = payrollService.calculate(request);
        return ResponseEntity.created(URI.create("/api/v1/payroll/runs/" + run.id())).body(run);
    }

    @GetMapping("/runs/{id}")
    public PayrollRun findRun(@PathVariable UUID id) {
        return payrollService.findRun(id);
    }

    @PostMapping("/runs/{id}/finalize")
    public PayrollRun finalizeRun(@PathVariable UUID id) {
        return payrollService.finalizeRun(id);
    }

    @DeleteMapping("/runs/{id}")
    public ResponseEntity<Void> deleteRun(@PathVariable UUID id) {
        payrollService.deleteRun(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/runs/{id}/payslips")
    public List<Payslip> findPayslips(@PathVariable UUID id) {
        return payrollService.findPayslips(id);
    }

    @GetMapping("/employees/{employeeId}/payslips")
    public List<Payslip> findPayslipsForEmployee(@PathVariable UUID employeeId) {
        return payrollService.findPayslipsForEmployee(employeeId);
    }

    @GetMapping("/payslips/{id}")
    public Payslip findPayslip(@PathVariable UUID id) {
        return payrollService.findPayslip(id);
    }

    /** Printable payslip (open in a browser, then print / save as PDF). */
    @GetMapping(value = "/payslips/{id}/document", produces = MediaType.TEXT_HTML_VALUE)
    public String payslipDocument(@PathVariable UUID id) {
        return PayslipDocument.render(payrollService.findPayslip(id));
    }
}
