package com.workforceos.payroll;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Renders a self-contained, print-friendly HTML payslip. */
final class PayslipDocument {

    private PayslipDocument() {
    }

    static String render(Payslip p) {
        String c = escape(p.currency());
        return """
                <!doctype html>
                <html lang="en"><head><meta charset="utf-8">
                <meta name="viewport" content="width=device-width, initial-scale=1">
                <title>Payslip %s - %s</title>
                <style>
                  body{font-family:system-ui,-apple-system,Segoe UI,sans-serif;color:#1f2933;margin:0;padding:32px;background:#f5f7fa}
                  .slip{max-width:720px;margin:0 auto;background:#fff;border:1px solid #d9e2ec;border-radius:8px;padding:32px}
                  h1{font-size:20px;margin:0 0 4px} .muted{color:#627d98;font-size:13px}
                  .meta{display:grid;grid-template-columns:1fr 1fr;gap:4px 24px;margin:20px 0;font-size:14px}
                  table{width:100%%;border-collapse:collapse;font-size:14px;margin-top:12px}
                  th{text-align:left;color:#486581;font-weight:600;border-bottom:1px solid #d9e2ec;padding:8px 0}
                  td{padding:6px 0;border-bottom:1px solid #f0f4f8} td.n{text-align:right;font-variant-numeric:tabular-nums}
                  tr.total td{font-weight:600;border-top:1px solid #bcccdc}
                  .net{margin-top:24px;padding:16px;background:#f0f4f8;border-radius:6px;display:flex;justify-content:space-between;font-size:18px;font-weight:700}
                  @media print{body{background:#fff;padding:0}.slip{border:none}}
                </style></head><body><div class="slip">
                <h1>Payslip</h1><div class="muted">Period %s</div>
                <div class="meta">
                  <div><span class="muted">Employee</span><br>%s</div>
                  <div><span class="muted">Employee number</span><br>%s</div>
                </div>
                <table><thead><tr><th>Earnings</th><th class="n">%s</th></tr></thead><tbody>
                  <tr><td>Base salary</td><td class="n">%s</td></tr>
                  <tr><td>Fixed allowance</td><td class="n">%s</td></tr>
                  <tr><td>Overtime (%s h)</td><td class="n">%s</td></tr>
                  <tr class="total"><td>Gross pay</td><td class="n">%s</td></tr>
                </tbody></table>
                <table><thead><tr><th>Deductions</th><th class="n">%s</th></tr></thead><tbody>
                  <tr><td>Tax</td><td class="n">%s</td></tr>
                  <tr><td>Other deductions</td><td class="n">%s</td></tr>
                  <tr class="total"><td>Total deductions</td><td class="n">%s</td></tr>
                </tbody></table>
                <div class="net"><span>Net pay</span><span>%s %s</span></div>
                </div></body></html>
                """.formatted(
                escape(p.employeeName()), escape(p.period()), escape(p.period()),
                escape(p.employeeName()), escape(p.employeeNumber()),
                c, money(p.baseSalary()), money(p.fixedAllowance()), p.overtimeHours().toPlainString(),
                money(p.overtimePay()), money(p.grossPay()),
                c, money(p.tax()), money(p.otherDeductions()), money(p.totalDeductions()),
                c, money(p.netPay()));
    }

    private static String money(BigDecimal value) {
        return new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.US)).format(value);
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
