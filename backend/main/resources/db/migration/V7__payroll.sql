CREATE TABLE payroll_profiles (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations (id),
    employee_id UUID NOT NULL REFERENCES employees (id),
    currency VARCHAR(3) NOT NULL,
    base_salary NUMERIC(14, 2) NOT NULL,
    fixed_allowance NUMERIC(14, 2) NOT NULL,
    other_deductions NUMERIC(14, 2) NOT NULL,
    tax_rate NUMERIC(6, 4) NOT NULL,
    overtime_multiplier NUMERIC(5, 2) NOT NULL,
    standard_monthly_hours NUMERIC(6, 2) NOT NULL,
    CONSTRAINT uq_payroll_profiles_employee UNIQUE (organization_id, employee_id)
);

CREATE TABLE payroll_runs (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations (id),
    period VARCHAR(7) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_by VARCHAR(255) NOT NULL,
    calculated_at TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    finalized_at TIMESTAMP(6) WITH TIME ZONE,
    CONSTRAINT uq_payroll_runs_period UNIQUE (organization_id, period)
);

CREATE TABLE payslips (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations (id),
    payroll_run_id UUID NOT NULL REFERENCES payroll_runs (id) ON DELETE CASCADE,
    employee_id UUID NOT NULL REFERENCES employees (id),
    employee_number VARCHAR(255) NOT NULL,
    employee_name VARCHAR(511) NOT NULL,
    period VARCHAR(7) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    base_salary NUMERIC(14, 2) NOT NULL,
    fixed_allowance NUMERIC(14, 2) NOT NULL,
    overtime_hours NUMERIC(8, 2) NOT NULL,
    overtime_pay NUMERIC(14, 2) NOT NULL,
    gross_pay NUMERIC(14, 2) NOT NULL,
    tax NUMERIC(14, 2) NOT NULL,
    other_deductions NUMERIC(14, 2) NOT NULL,
    total_deductions NUMERIC(14, 2) NOT NULL,
    net_pay NUMERIC(14, 2) NOT NULL
);

CREATE INDEX idx_payslips_run ON payslips (payroll_run_id);
CREATE INDEX idx_payslips_employee ON payslips (organization_id, employee_id);
