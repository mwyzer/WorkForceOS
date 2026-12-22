import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { Employee, EmployeeService } from '../employees/employee.service';
import {
  PayrollProfile,
  PayrollRun,
  PayrollService,
  Payslip,
  SavePayrollProfilePayload
} from './payroll.service';

export interface EmployeePayrollRow {
  employee: Employee;
  profile: PayrollProfile | null;
}

@Component({
  selector: 'app-payroll',
  templateUrl: './payroll.component.html',
  styleUrls: ['./payroll.component.scss']
})
export class PayrollComponent implements OnInit {
  loading = true;
  forbidden = false;
  errorMessage: string | null = null;
  feedbackMessage: string | null = null;

  employees: Employee[] = [];
  profilesByEmployee = new Map<string, PayrollProfile>();
  runs: PayrollRun[] = [];

  periodInput: string = this.defaultPeriod();
  calculating = false;
  processingRunId: string | null = null;

  selectedRun: PayrollRun | null = null;
  payslips: Payslip[] = [];
  loadingPayslips = false;

  inspectedPayslip: Payslip | null = null;
  payslipDialogOpen = false;
  openingDocumentId: string | null = null;

  profileSearch = '';
  profileDialogOpen = false;
  savingProfile = false;
  editingRow: EmployeePayrollRow | null = null;
  profileForm: FormGroup;

  constructor(
    private readonly payrollService: PayrollService,
    private readonly employeeService: EmployeeService,
    private readonly fb: FormBuilder
  ) {
    this.profileForm = this.fb.group({
      currency: ['IDR', [Validators.required, Validators.minLength(3), Validators.maxLength(3)]],
      baseSalary: [0, [Validators.required, Validators.min(0)]],
      fixedAllowance: [0, [Validators.required, Validators.min(0)]],
      otherDeductions: [0, [Validators.required, Validators.min(0)]],
      taxPercent: [5, [Validators.required, Validators.min(0), Validators.max(100)]],
      overtimeMultiplier: [1.5, [Validators.required, Validators.min(0)]],
      standardMonthlyHours: [173, [Validators.required, Validators.min(1)]]
    });
  }

  ngOnInit(): void {
    this.loadAll();
  }

  get employeeRows(): EmployeePayrollRow[] {
    const term = this.profileSearch.trim().toLowerCase();
    return this.employees
      .map((employee) => ({
        employee,
        profile: this.profilesByEmployee.get(employee.id) ?? null
      }))
      .filter((row) => {
        if (!term) {
          return true;
        }
        const hay = `${row.employee.employeeNumber} ${row.employee.firstName} ${row.employee.lastName} ${row.employee.email}`.toLowerCase();
        return hay.includes(term);
      });
  }

  get activeEmployeesCount(): number {
    return this.employees.filter((e) => e.active).length;
  }

  get configuredActiveCount(): number {
    return this.employees.filter((e) => e.active && this.profilesByEmployee.has(e.id)).length;
  }

  get draftRunsCount(): number {
    return this.runs.filter((r) => r.status === 'DRAFT').length;
  }

  get finalizedRunsCount(): number {
    return this.runs.filter((r) => r.status === 'FINALIZED').length;
  }

  get primaryCurrency(): string {
    const firstProfile = this.profilesByEmployee.values().next().value as PayrollProfile | undefined;
    return firstProfile?.currency ?? 'IDR';
  }

  loadAll(): void {
    this.loading = true;
    this.forbidden = false;
    this.errorMessage = null;

    forkJoin({
      employees: this.employeeService.getEmployees(),
      profiles: this.payrollService.getProfiles(),
      runs: this.payrollService.getRuns()
    }).subscribe({
      next: ({ employees, profiles, runs }) => {
        this.employees = employees;
        this.profilesByEmployee = new Map(profiles.map((p) => [p.employeeId, p]));
        this.runs = runs;
        this.loading = false;

        if (runs.length > 0) {
          const keep = this.selectedRun
            ? runs.find((r) => r.id === this.selectedRun?.id) ?? runs[0]
            : runs[0];
          this.selectRun(keep);
        } else {
          this.selectedRun = null;
          this.payslips = [];
        }
      },
      error: (err: HttpErrorResponse) => {
        this.loading = false;
        if (err.status === 403) {
          this.forbidden = true;
          this.errorMessage =
            'Payroll administration requires ADMIN privileges. Sign in with an administrator account to manage compensation and payroll runs.';
        } else {
          this.errorMessage = err.error?.message || 'Could not load payroll data. Check backend connectivity and try again.';
        }
      }
    });
  }

  calculatePeriod(): void {
    const period = (this.periodInput || '').trim();
    if (!/^\d{4}-\d{2}$/.test(period) || this.calculating) {
      this.errorMessage = 'Select a valid payroll month in YYYY-MM format.';
      return;
    }

    this.calculating = true;
    this.errorMessage = null;
    this.feedbackMessage = null;

    this.payrollService.calculateRun(period).subscribe({
      next: (run) => {
        this.calculating = false;
        this.upsertRun(run);
        this.selectRun(run);
        this.showFeedback(
          run.payslipCount > 0
            ? `Calculated ${run.period} draft payroll (${run.payslipCount} payslips).`
            : `Created ${run.period} draft with 0 payslips. Configure active employee salary profiles below and recalculate.`
        );
      },
      error: (err: HttpErrorResponse) => {
        this.calculating = false;
        this.errorMessage = err.error?.message || 'Could not calculate payroll for the selected period.';
      }
    });
  }

  selectRun(run: PayrollRun): void {
    this.selectedRun = run;
    this.loadingPayslips = true;
    this.payrollService.getPayslipsForRun(run.id).subscribe({
      next: (slips) => {
        this.payslips = slips;
        this.loadingPayslips = false;
      },
      error: () => {
        this.payslips = [];
        this.loadingPayslips = false;
        this.errorMessage = `Could not load payslips for period ${run.period}.`;
      }
    });
  }

  finalizeRun(run: PayrollRun): void {
    if (run.status !== 'DRAFT' || this.processingRunId) {
      return;
    }
    const ok = window.confirm(
      `Finalize payroll for ${run.period} (${run.payslipCount} payslips)? Finalized runs are locked and publish a domain event.`
    );
    if (!ok) {
      return;
    }

    this.processingRunId = run.id;
    this.errorMessage = null;
    this.payrollService.finalizeRun(run.id).subscribe({
      next: (updated) => {
        this.processingRunId = null;
        this.upsertRun(updated);
        if (this.selectedRun?.id === updated.id) {
          this.selectedRun = updated;
        }
        this.showFeedback(`Payroll for ${updated.period} is now FINALIZED.`);
      },
      error: (err: HttpErrorResponse) => {
        this.processingRunId = null;
        this.errorMessage = err.error?.message || 'Could not finalize payroll run.';
      }
    });
  }

  deleteRun(run: PayrollRun): void {
    if (run.status !== 'DRAFT' || this.processingRunId) {
      return;
    }
    const ok = window.confirm(`Delete DRAFT payroll run for ${run.period}?`);
    if (!ok) {
      return;
    }

    this.processingRunId = run.id;
    this.errorMessage = null;
    this.payrollService.deleteRun(run.id).subscribe({
      next: () => {
        this.processingRunId = null;
        this.runs = this.runs.filter((r) => r.id !== run.id);
        if (this.selectedRun?.id === run.id) {
          if (this.runs.length > 0) {
            this.selectRun(this.runs[0]);
          } else {
            this.selectedRun = null;
            this.payslips = [];
          }
        }
        this.showFeedback(`Deleted draft payroll run for ${run.period}.`);
      },
      error: (err: HttpErrorResponse) => {
        this.processingRunId = null;
        this.errorMessage = err.error?.message || 'Could not delete draft payroll run.';
      }
    });
  }

  openProfileModal(row: EmployeePayrollRow): void {
    this.editingRow = row;
    const p = row.profile;
    this.profileForm.reset({
      currency: p?.currency ?? 'IDR',
      baseSalary: p?.baseSalary ?? 5000000,
      fixedAllowance: p?.fixedAllowance ?? 500000,
      otherDeductions: p?.otherDeductions ?? 0,
      taxPercent: p != null ? Number((p.taxRate * 100).toFixed(2)) : 5,
      overtimeMultiplier: p?.overtimeMultiplier ?? 1.5,
      standardMonthlyHours: p?.standardMonthlyHours ?? 173
    });
    this.profileDialogOpen = true;
  }

  closeProfileModal(): void {
    if (!this.savingProfile) {
      this.profileDialogOpen = false;
      this.editingRow = null;
    }
  }

  saveProfile(): void {
    if (!this.editingRow || this.profileForm.invalid) {
      this.profileForm.markAllAsTouched();
      return;
    }

    const raw = this.profileForm.value;
    const payload: SavePayrollProfilePayload = {
      currency: String(raw.currency || 'IDR').trim().toUpperCase(),
      baseSalary: Number(raw.baseSalary),
      fixedAllowance: Number(raw.fixedAllowance),
      otherDeductions: Number(raw.otherDeductions),
      taxRate: Number((Number(raw.taxPercent) / 100).toFixed(4)),
      overtimeMultiplier: Number(raw.overtimeMultiplier),
      standardMonthlyHours: Number(raw.standardMonthlyHours)
    };

    this.savingProfile = true;
    this.errorMessage = null;
    const emp = this.editingRow.employee;

    this.payrollService.saveProfile(emp.id, payload).subscribe({
      next: (saved) => {
        this.savingProfile = false;
        this.profilesByEmployee.set(emp.id, saved);
        this.profileDialogOpen = false;
        this.editingRow = null;
        this.showFeedback(`Saved salary profile for ${emp.firstName} ${emp.lastName}.`);
      },
      error: (err: HttpErrorResponse) => {
        this.savingProfile = false;
        this.errorMessage = err.error?.message || 'Could not save salary profile.';
      }
    });
  }

  inspectPayslip(slip: Payslip): void {
    this.inspectedPayslip = slip;
    this.payslipDialogOpen = true;
  }

  openPrintablePayslip(slip: Payslip): void {
    if (this.openingDocumentId) {
      return;
    }
    this.openingDocumentId = slip.id;
    this.payrollService.getPayslipDocumentHtml(slip.id).subscribe({
      next: (html) => {
        this.openingDocumentId = null;
        const blob = new Blob([html], { type: 'text/html;charset=utf-8' });
        const url = URL.createObjectURL(blob);
        window.open(url, '_blank', 'noopener');
        setTimeout(() => URL.revokeObjectURL(url), 60_000);
      },
      error: () => {
        this.openingDocumentId = null;
        this.errorMessage = 'Could not generate printable payslip document.';
      }
    });
  }

  formatMoney(amount: number | null | undefined, currency?: string): string {
    const code = (currency || this.primaryCurrency || 'IDR').toUpperCase();
    const val = Number(amount ?? 0);
    try {
      return new Intl.NumberFormat('en-US', {
        style: 'currency',
        currency: code,
        maximumFractionDigits: code === 'IDR' ? 0 : 2
      }).format(val);
    } catch {
      return `${code} ${val.toLocaleString('en-US')}`;
    }
  }

  formatPercent(rateDecimal: number | null | undefined): string {
    return `${Number(((rateDecimal ?? 0) * 100).toFixed(2))}%`;
  }

  private upsertRun(run: PayrollRun): void {
    const next = [run, ...this.runs.filter((r) => r.id !== run.id)];
    next.sort((a, b) => b.period.localeCompare(a.period));
    this.runs = next;
  }

  private showFeedback(message: string): void {
    this.feedbackMessage = message;
    setTimeout(() => {
      if (this.feedbackMessage === message) {
        this.feedbackMessage = null;
      }
    }, 6000);
  }

  private defaultPeriod(): string {
    const now = new Date();
    const y = now.getFullYear();
    const m = String(now.getMonth() + 1).padStart(2, '0');
    return `${y}-${m}`;
  }
}
