package com.ems;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

/** Runs the whole app against an in-memory database and calls it the way the frontend does. */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:emstest;DB_CLOSE_DELAY=-1",
        "spring.jpa.show-sql=false",
        "app.admin.email=admin@test.local",
        "app.admin.password=admin-pass"
})
@AutoConfigureMockMvc
class EmsApiTest {

    record Account(long id, String email, String token) {}

    record Reply(int status, String body, JsonNode json) {}

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    Account admin;
    Account manager;
    Account otherManager;
    Account employee;

    @BeforeEach
    void setUpPeople() throws Exception {
        admin = login("admin@test.local", "admin-pass");
        manager = register("Maya Manager");
        otherManager = register("Omar Other");
        employee = register("Esha Employee");
        ok(call(HttpMethod.PUT, "/api/employees/" + manager.id() + "?role=MANAGER", admin, null));
        ok(call(HttpMethod.PUT, "/api/employees/" + otherManager.id() + "?role=MANAGER", admin, null));
        ok(call(HttpMethod.PUT, "/api/employees/" + employee.id() + "?managerId=" + manager.id(), admin, null));
    }

    // ---- sign-up and roles ----

    @Test
    void signUpAlwaysCreatesAnEmployeeEvenWhenAskingForAdmin() throws Exception {
        Map<String, Object> body = person("Sneaky", newEmail());
        body.put("role", "ADMIN");
        Reply reply = call(HttpMethod.POST, "/api/auth/register", null, body);
        ok(reply);
        assertThat(reply.json().get("role").asText()).isEqualTo("EMPLOYEE");
    }

    @Test
    void failedSignUpLeavesNoAccountBehind() throws Exception {
        Map<String, Object> body = person("Retry", newEmail());
        body.put("managerId", 999999);
        assertThat(call(HttpMethod.POST, "/api/auth/register", null, body).status()).isEqualTo(400);
        body.remove("managerId");
        ok(call(HttpMethod.POST, "/api/auth/register", null, body));
    }

    @Test
    void onlyAnAdminCanChangeRoles() throws Exception {
        String url = "/api/employees/" + employee.id() + "?role=ADMIN";
        assertThat(call(HttpMethod.PUT, url, employee, null).status()).isEqualTo(403);
        assertThat(call(HttpMethod.PUT, url, manager, null).status()).isEqualTo(403);
    }

    @Test
    void nobodyCanBeTheirOwnManager() throws Exception {
        String url = "/api/employees/" + manager.id() + "?managerId=" + manager.id();
        assertThat(call(HttpMethod.PUT, url, admin, null).status()).isEqualTo(400);
    }

    @Test
    void wrongPasswordMissingTokenAndBrokenTokenAreUnauthorized() throws Exception {
        assertThat(call(HttpMethod.POST, "/api/auth/login", null,
                Map.of("email", employee.email(), "password", "wrong")).status()).isEqualTo(401);
        String url = "/api/leave/employee/" + employee.id();
        assertThat(call(HttpMethod.GET, url, null, null).status()).isEqualTo(401);
        assertThat(call(HttpMethod.GET, url, new Account(0, "", "not-a-token"), null).status()).isEqualTo(401);
    }

    // ---- leave ----

    @Test
    void managerApprovesLeaveAndTheBalanceDropsOnlyThen() throws Exception {
        long leaveId = applyForLeave(3);
        assertThat(balance()).isEqualTo(20);

        Reply pending = call(HttpMethod.GET, "/api/leave/manager/" + manager.id() + "/pending", manager, null);
        ok(pending);
        assertThat(pending.json()).hasSize(1);
        assertThat(pending.json().get(0).at("/employee/fullName").asText()).isEqualTo("Esha Employee");

        Reply approved = call(HttpMethod.PUT, "/api/leave/" + leaveId + "/approve", manager, null);
        ok(approved);
        assertThat(approved.json().get("status").asText()).isEqualTo("APPROVED");
        assertThat(approved.json().at("/reviewedBy/id").asLong()).isEqualTo(manager.id());
        assertThat(balance()).isEqualTo(17);

        assertThat(call(HttpMethod.PUT, "/api/leave/" + leaveId + "/approve", manager, null).status()).isEqualTo(400);
        assertThat(balance()).isEqualTo(17);
    }

    @Test
    void rejectedLeaveCostsNothing() throws Exception {
        long leaveId = applyForLeave(2);
        Reply rejected = call(HttpMethod.PUT, "/api/leave/" + leaveId + "/reject", manager, null);
        ok(rejected);
        assertThat(rejected.json().get("status").asText()).isEqualTo("REJECTED");
        assertThat(balance()).isEqualTo(20);
    }

    @Test
    void exactBalanceIsAllowedAndOneDayMoreIsNot() throws Exception {
        assertThat(applyFor(employee.id(), 21, employee).status()).isEqualTo(400);
        long first = applyForLeave(20);
        long second = applyForLeave(1);
        ok(call(HttpMethod.PUT, "/api/leave/" + first + "/approve", manager, null));
        assertThat(balance()).isZero();
        assertThat(call(HttpMethod.PUT, "/api/leave/" + second + "/approve", manager, null).status()).isEqualTo(400);
        assertThat(balance()).isZero();
    }

    @Test
    void anotherTeamsManagerCannotSeeOrReviewTheRequest() throws Exception {
        long leaveId = applyForLeave(1);
        assertThat(call(HttpMethod.PUT, "/api/leave/" + leaveId + "/approve", otherManager, null).status()).isEqualTo(403);
        // the old way of claiming to be someone else
        assertThat(call(HttpMethod.PUT, "/api/leave/" + leaveId + "/approve?reviewerEmployeeId=" + manager.id(),
                otherManager, null).status()).isEqualTo(403);
        assertThat(call(HttpMethod.GET, "/api/leave/manager/" + manager.id() + "/pending", otherManager, null).status())
                .isEqualTo(403);
        assertThat(call(HttpMethod.GET, "/api/leave/employee/" + employee.id(), otherManager, null).status())
                .isEqualTo(403);
        assertThat(applyFor(employee.id(), 1, otherManager).status()).isEqualTo(403);
    }

    @Test
    void nobodyApprovesTheirOwnLeaveUnlessAdmin() throws Exception {
        long employeesLeave = applyForLeave(1);
        assertThat(call(HttpMethod.PUT, "/api/leave/" + employeesLeave + "/approve", employee, null).status()).isEqualTo(403);

        Reply managersLeave = applyFor(manager.id(), 1, manager);
        ok(managersLeave);
        String approve = "/api/leave/" + managersLeave.json().get("id").asLong() + "/approve";
        assertThat(call(HttpMethod.PUT, approve, manager, null).status()).isEqualTo(403);
        ok(call(HttpMethod.PUT, approve, admin, null));
    }

    // ---- attendance ----

    @Test
    void checkInAndOutOncePerDay() throws Exception {
        String base = "/api/attendance/" + employee.id();
        assertThat(call(HttpMethod.POST, base + "/check-out", employee, null).status()).isEqualTo(400);
        ok(call(HttpMethod.POST, base + "/check-in", employee, null));
        assertThat(call(HttpMethod.POST, base + "/check-in", employee, null).status()).isEqualTo(400);
        ok(call(HttpMethod.POST, base + "/check-out", employee, null));

        Reply history = call(HttpMethod.GET, base + "/history", employee, null);
        ok(history);
        assertThat(history.json()).hasSize(1);
        assertThat(history.json().get(0).get("checkInTime").isNull()).isFalse();
        assertThat(history.json().get(0).get("checkOutTime").isNull()).isFalse();
    }

    @Test
    void attendanceIsOpenToTheOwnTeamOnly() throws Exception {
        String history = "/api/attendance/" + employee.id() + "/history";
        ok(call(HttpMethod.GET, history, manager, null));
        ok(call(HttpMethod.GET, history, admin, null));
        assertThat(call(HttpMethod.GET, history, otherManager, null).status()).isEqualTo(403);
        assertThat(call(HttpMethod.GET, "/api/attendance/" + manager.id() + "/history", employee, null).status())
                .isEqualTo(403);
        assertThat(call(HttpMethod.GET, "/api/attendance/date", employee, null).status()).isEqualTo(403);
        ok(call(HttpMethod.GET, "/api/attendance/date", admin, null));
    }

    // ---- what must never leave the server ----

    @Test
    void responsesNeverContainAccountDetails() throws Exception {
        long leaveId = applyForLeave(1);
        ok(call(HttpMethod.POST, "/api/attendance/" + employee.id() + "/check-in", employee, null));
        Reply[] replies = {
                call(HttpMethod.GET, "/api/leave/employee/" + employee.id(), employee, null),
                call(HttpMethod.GET, "/api/leave/pending", admin, null),
                call(HttpMethod.PUT, "/api/leave/" + leaveId + "/approve", manager, null),
                call(HttpMethod.GET, "/api/attendance/" + employee.id() + "/history", employee, null),
                call(HttpMethod.GET, "/api/attendance/date", admin, null),
                call(HttpMethod.GET, "/api/employees", admin, null)
        };
        for (Reply reply : replies) {
            ok(reply);
            assertThat(reply.body()).contains("Esha Employee").doesNotContain("password", "$2a$", "authorities");
        }
    }

    // ---- deleting people ----

    @Test
    void deletingSomeoneRemovesTheirRecordsAndLogin() throws Exception {
        applyForLeave(1);
        ok(call(HttpMethod.POST, "/api/attendance/" + employee.id() + "/check-in", employee, null));
        assertThat(call(HttpMethod.DELETE, "/api/employees/" + employee.id(), admin, null).status()).isEqualTo(204);
        assertThat(call(HttpMethod.GET, "/api/employees/" + employee.id(), admin, null).status()).isEqualTo(404);
        assertThat(call(HttpMethod.POST, "/api/auth/login", null,
                Map.of("email", employee.email(), "password", "secret-pass")).status()).isEqualTo(401);
    }

    @Test
    void deletingAManagerKeepsTheirTeamAndPastReviews() throws Exception {
        long leaveId = applyForLeave(1);
        ok(call(HttpMethod.PUT, "/api/leave/" + leaveId + "/approve", manager, null));
        assertThat(call(HttpMethod.DELETE, "/api/employees/" + manager.id(), admin, null).status()).isEqualTo(204);

        Reply member = call(HttpMethod.GET, "/api/employees/" + employee.id(), admin, null);
        ok(member);
        assertThat(member.json().get("managerId").isNull()).isTrue();
        Reply leave = call(HttpMethod.GET, "/api/leave/employee/" + employee.id(), employee, null);
        ok(leave);
        assertThat(leave.json().get(0).get("status").asText()).isEqualTo("APPROVED");
    }

    // ---- helpers ----

    private long applyForLeave(int days) throws Exception {
        Reply reply = applyFor(employee.id(), days, employee);
        ok(reply);
        return reply.json().get("id").asLong();
    }

    private Reply applyFor(long employeeId, int days, Account as) throws Exception {
        LocalDate start = LocalDate.now().plusDays(7);
        return call(HttpMethod.POST, "/api/leave/apply/" + employeeId, as, Map.of(
                "startDate", start.toString(),
                "endDate", start.plusDays(days - 1L).toString(),
                "reason", "Family event"));
    }

    private int balance() throws Exception {
        Reply reply = call(HttpMethod.GET, "/api/employees/" + employee.id(), admin, null);
        ok(reply);
        return reply.json().get("annualLeaveBalance").asInt();
    }

    private Account register(String name) throws Exception {
        String email = newEmail();
        Reply reply = call(HttpMethod.POST, "/api/auth/register", null, person(name, email));
        ok(reply);
        return new Account(reply.json().get("employeeId").asLong(), email, reply.json().get("token").asText());
    }

    private Account login(String email, String password) throws Exception {
        Reply reply = call(HttpMethod.POST, "/api/auth/login", null, Map.of("email", email, "password", password));
        ok(reply);
        return new Account(reply.json().get("employeeId").asLong(), email, reply.json().get("token").asText());
    }

    private static String newEmail() {
        return UUID.randomUUID() + "@test.local";
    }

    private static Map<String, Object> person(String name, String email) {
        return new HashMap<>(Map.of("fullName", name, "email", email, "password", "secret-pass",
                "department", "Engineering", "designation", "Developer"));
    }

    private static void ok(Reply reply) {
        assertThat(reply.status()).as(reply.body()).isEqualTo(200);
    }

    private Reply call(HttpMethod method, String url, Account as, Object body) throws Exception {
        MockHttpServletRequestBuilder req = request(method, url);
        if (as != null) {
            req.header("Authorization", "Bearer " + as.token());
        }
        if (body != null) {
            req.contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(body));
        }
        var response = mvc.perform(req).andReturn().getResponse();
        String text = response.getContentAsString();
        return new Reply(response.getStatus(), text, text.isBlank() ? null : mapper.readTree(text));
    }
}
