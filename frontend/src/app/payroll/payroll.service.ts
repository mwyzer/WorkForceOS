import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface PayrollProfile {
  id: string;
  employeeId: string;
  currency: string;
  baseSalary: number;
  fixedAllowance: number;
  otherDeductions: number;
  taxRate: number;
  overtimeMultiplier: number;
  standardMonthlyHours: number;
}

export interface SavePayrollProfilePayload {
  currency: string;
  baseSalary: number;
  fixedAllowance: number;
  otherDeductions: number;
  taxRate: number;
  overtimeMultiplier: number;
  standardMonthlyHours: number;
}

export type PayrollRunStatus = 'DRAFT' | 'FINALIZED';

export interface PayrollRun {
  id: string;
  period: string;
  status: PayrollRunStatus;
  createdBy: string;
  calculatedAt: string;
  finalizedAt: string | null;
  payslipCount: number;
  totalNetPay: number;
}

export interface Payslip {
  id: string;
  payrollRunId: string;
  employeeId: string;
  employeeNumber: string;
  employeeName: string;
  period: string;
  currency: string;
  baseSalary: number;
  fixedAllowance: number;
  overtimeHours: number;
  overtimePay: number;
  grossPay: number;
  tax: number;
  otherDeductions: number;
  totalDeductions: number;
  netPay: number;
}

@Injectable({ providedIn: 'root' })
export class PayrollService {
  constructor(private readonly http: HttpClient) {}

  getProfiles(): Observable<PayrollProfile[]> {
    return this.http.get<PayrollProfile[]>('/api/v1/payroll/profiles');
  }

  saveProfile(employeeId: string, payload: SavePayrollProfilePayload): Observable<PayrollProfile> {
    return this.http.put<PayrollProfile>(`/api/v1/payroll/profiles/${employeeId}`, payload);
  }

  getRuns(): Observable<PayrollRun[]> {
    return this.http.get<PayrollRun[]>('/api/v1/payroll/runs');
  }

  calculateRun(period: string): Observable<PayrollRun> {
    return this.http.post<PayrollRun>('/api/v1/payroll/runs', { period });
  }

  finalizeRun(runId: string): Observable<PayrollRun> {
    return this.http.post<PayrollRun>(`/api/v1/payroll/runs/${runId}/finalize`, {});
  }

  deleteRun(runId: string): Observable<void> {
    return this.http.delete<void>(`/api/v1/payroll/runs/${runId}`);
  }

  getPayslipsForRun(runId: string): Observable<Payslip[]> {
    return this.http.get<Payslip[]>(`/api/v1/payroll/runs/${runId}/payslips`);
  }

  getPayslipDocumentHtml(payslipId: string): Observable<string> {
    return this.http.get(`/api/v1/payroll/payslips/${payslipId}/document`, {
      responseType: 'text'
    });
  }
}
