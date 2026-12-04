package com.workforceos.payroll;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.YearMonth;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;
import com.workforceos.bootstrap.WorkforceOsApplication;

@SpringBootTest(classes = WorkforceOsApplication.class)
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@TestPropertySource(properties = "spring.security.enabled=false")
class PayrollControllerTests {

    @Autowired
    private MockMvc mockMvc;

    private String postJson(String url, String body) throws Exception {
        return mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().is2xxSuccessful())
                .andReturn().getResponse().getContentAsString();
    }

    private String createEmployee(String number) throws Exception {
        String departmentId = JsonPath.read(postJson("/api/v1/departments", "{\"name\":\"Ops " + number + "\"}"), "$.id");
        String teamId = JsonPath.read(postJson("/api/v1/teams",
                "{\"departmentId\":\"" + departmentId + "\",\"name\":\"Shift " + number + "\"}"), "$.id");
        return JsonPath.read(postJson("/api/v1/employees", """
                {"employeeNumber":"%s","firstName":"Sari","lastName":"Dewi","email":"%s@example.com",
                 "departmentId":"%s","teamId":"%s"}
                """.formatted(number, number.toLowerCase(), departmentId, teamId)), "$.id");
    }

    @Test
    void calculatesPayslipsWithApprovedOvertimeAndFinalizes() throws Exception {
        String employeeId = createEmployee("PAY-001");
        YearMonth period = YearMonth.now().plusMonths(1);
        LocalDate overtimeDay = period.atDay(10);

        mockMvc.perform(put("/api/v1/payroll/profiles/{id}", employeeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"baseSalary\":8650000,\"fixedAllowance\":500000,\"otherDeductions\":100000,"
                                + "\"taxRate\":0.05}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currency").value("IDR"))
                .andExpect(jsonPath("$.overtimeMultiplier").value(1.5));

        String overtimeId = JsonPath.read(postJson("/api/v1/overtime-requests",
                "{\"employeeId\":\"" + employeeId + "\",\"date\":\"" + overtimeDay + "\",\"hours\":10,"
                        + "\"reason\":\"Stocktake\"}"), "$.id");
        postJson("/api/v1/overtime-requests/" + overtimeId + "/approve", "");

        String runId = JsonPath.read(postJson("/api/v1/payroll/runs", "{\"period\":\"" + period + "\"}"), "$.id");

        mockMvc.perform(get("/api/v1/payroll/runs/{id}/payslips", runId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].employeeName").value("Sari Dewi"))
                .andExpect(jsonPath("$[0].overtimeHours").value(10.0))
                .andExpect(jsonPath("$[0].overtimePay").value(750000.0))
                .andExpect(jsonPath("$[0].grossPay").value(9900000.0))
                .andExpect(jsonPath("$[0].netPay").value(9305000.0));

        // Recalculating a DRAFT run replaces its payslips instead of duplicating them.
        postJson("/api/v1/payroll/runs", "{\"period\":\"" + period + "\"}");
        mockMvc.perform(get("/api/v1/payroll/runs/{id}", runId))
                .andExpect(jsonPath("$.payslipCount").value(1))
                .andExpect(jsonPath("$.status").value("DRAFT"));

        mockMvc.perform(post("/api/v1/payroll/runs/{id}/finalize", runId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FINALIZED"))
                .andExpect(jsonPath("$.totalNetPay").value(9305000.0));

        mockMvc.perform(post("/api/v1/payroll/runs").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"period\":\"" + period + "\"}"))
                .andExpect(status().isConflict());
        mockMvc.perform(delete("/api/v1/payroll/runs/{id}", runId))
                .andExpect(status().isConflict());

        String payslipId = JsonPath.read(mockMvc.perform(get("/api/v1/payroll/employees/{id}/payslips", employeeId))
                .andReturn().getResponse().getContentAsString(), "$[0].id");
        mockMvc.perform(get("/api/v1/payroll/payslips/{id}/document", payslipId))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
                .andExpect(content().string(containsString("9,305,000.00")));
    }

    @Test
    void skipsEmployeesWithoutProfileAndValidatesInput() throws Exception {
        createEmployee("PAY-002");

        mockMvc.perform(post("/api/v1/payroll/runs").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"period\":\"2026/11\"}"))
                .andExpect(status().isBadRequest());

        String runId = JsonPath.read(postJson("/api/v1/payroll/runs", "{\"period\":\"2026-11\"}"), "$.id");
        mockMvc.perform(get("/api/v1/payroll/runs/{id}", runId))
                .andExpect(jsonPath("$.payslipCount").value(0));

        mockMvc.perform(delete("/api/v1/payroll/runs/{id}", runId))
                .andExpect(status().isNoContent());
    }

    @Test
    void rejectsInvalidProfile() throws Exception {
        String employeeId = createEmployee("PAY-003");

        mockMvc.perform(put("/api/v1/payroll/profiles/{id}", employeeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"baseSalary\":5000000,\"taxRate\":5}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(put("/api/v1/payroll/profiles/{id}", employeeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fixedAllowance\":100}"))
                .andExpect(status().isBadRequest());
    }
}
