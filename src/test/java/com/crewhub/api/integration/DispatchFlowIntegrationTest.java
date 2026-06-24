package com.crewhub.api.integration;

import com.crewhub.api.dto.*;
import com.crewhub.api.enums.AssignmentMode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class DispatchFlowIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.flyway.enabled", () -> "false");
    }

    @Autowired private MockMvc mvc;
    @Autowired private JsonMapper jsonMapper;

    private UUID agencyId;
    private UUID adminUserId;
    private UUID worker1Id;
    private UUID worker2Id;
    private UUID worker1UserId;
    private UUID worker2UserId;
    private UUID clientId;

    @BeforeEach
    void setUp() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);

        // 1. Register agency
        var registerReq = new RegisterRequest("TestAgency", "agency+" + suffix + "@test.com", "07700000000",
                "Admin User", "admin+" + suffix + "@test.com", "password123");

        MvcResult result = mvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(registerReq)))
                .andExpect(status().isOk())
                .andReturn();

        var response = jsonMapper.readTree(result.getResponse().getContentAsString());
        agencyId = UUID.fromString(response.get("agencyId").asText());
        adminUserId = UUID.fromString(response.get("userId").asText());

        // 2. Create workers
        var workerReq1 = new CreateWorkerRequest("Dave Johnson", "07700000001", "dave+" + suffix + "@test.com", List.of("deep_clean", "dbs_check"), "pass123");
        result = mvc.perform(post("/api/v1/workers")
                        .header("X-Agency-Id", agencyId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(workerReq1)))
                .andExpect(status().isOk())
                .andReturn();
        var workerResp = jsonMapper.readValue(result.getResponse().getContentAsString(), WorkerResponse.class);
        worker1Id = workerResp.id();
        worker1UserId = workerResp.userId();

        var workerReq2 = new CreateWorkerRequest("Sarah Smith", "07700000002", "sarah+" + suffix + "@test.com", List.of("deep_clean"), "pass123");
        result = mvc.perform(post("/api/v1/workers")
                        .header("X-Agency-Id", agencyId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(workerReq2)))
                .andExpect(status().isOk())
                .andReturn();
        workerResp = jsonMapper.readValue(result.getResponse().getContentAsString(), WorkerResponse.class);
        worker2Id = workerResp.id();
        worker2UserId = workerResp.userId();

        // 3. Create client
        var clientReq = new CreateClientRequest("Mrs Connor", "Connor Corp", "sarah+" + suffix + "@connor.com", "07700000003");
        result = mvc.perform(post("/api/v1/clients")
                        .header("X-Agency-Id", agencyId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(clientReq)))
                .andExpect(status().isOk())
                .andReturn();
        var clientResp = jsonMapper.readValue(result.getResponse().getContentAsString(), ClientResponse.class);
        clientId = clientResp.id();
    }

    @Test
    void directFlow_adminPicksWorker_workerAccepts() throws Exception {
        // 1. Admin creates a DIRECT job
        var jobReq = new CreateJobRequest(clientId, null, "Deep clean - 3 bed house",
                "Full clean including oven", List.of("deep_clean"),
                LocalDate.now().plusDays(2), LocalTime.of(9, 0), LocalTime.of(13, 0),
                new BigDecimal("80.00"), 1, AssignmentMode.DIRECT);

        MvcResult result = mvc.perform(post("/api/v1/jobs")
                        .header("X-Agency-Id", agencyId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(jobReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.assignmentMode").value("DIRECT"))
                .andReturn();
        var jobResp = jsonMapper.readValue(result.getResponse().getContentAsString(), JobResponse.class);
        var jobId = jobResp.id();

        // 2. Admin checks available workers for that date
        mvc.perform(get("/api/v1/workers/available")
                        .header("X-Agency-Id", agencyId)
                        .param("date", LocalDate.now().plusDays(2).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2)); // both workers available

        // 3. Admin assigns worker1
        var assignReq = new AssignRequest(jobId, worker1Id, adminUserId);
        result = mvc.perform(post("/api/v1/assignments")
                        .header("X-Agency-Id", agencyId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(assignReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.workerId").value(worker1Id.toString()))
                .andReturn();
        var assignmentResp = jsonMapper.readValue(result.getResponse().getContentAsString(), AssignmentResponse.class);

        // 4. Verify job is now ASSIGNED (1 slot needed, 1 assigned)
        mvc.perform(get("/api/v1/jobs/" + jobId)
                        .header("X-Agency-Id", agencyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ASSIGNED"));

        // 5. Worker1 checks available workers — should now be unavailable for that date
        mvc.perform(get("/api/v1/workers/available")
                        .header("X-Agency-Id", agencyId)
                        .param("date", LocalDate.now().plusDays(2).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1)); // only worker2 now
    }

    @Test
    void firstClaimFlow_workersCompete_firstWins() throws Exception {
        // 1. Admin creates a FIRST_CLAIM job
        var jobReq = new CreateJobRequest(clientId, null, "Warehouse shift",
                "Night shift packing", List.of(),
                LocalDate.now().plusDays(3), LocalTime.of(20, 0), LocalTime.of(4, 0),
                new BigDecimal("120.00"), 1, AssignmentMode.FIRST_CLAIM);

        MvcResult result = mvc.perform(post("/api/v1/jobs")
                        .header("X-Agency-Id", agencyId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(jobReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.assignmentMode").value("FIRST_CLAIM"))
                .andReturn();
        var jobResp = jsonMapper.readValue(result.getResponse().getContentAsString(), JobResponse.class);
        var jobId = jobResp.id();

        // 2. Worker1 claims the job (first come first serve)
        result = mvc.perform(post("/api/worker/me/jobs/" + jobId + "/claim")
                        .header("X-User-Id", worker1UserId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"))
                .andReturn();

        // 3. Job should now be ASSIGNED
        mvc.perform(get("/api/v1/jobs/" + jobId)
                        .header("X-Agency-Id", agencyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ASSIGNED"));

        // 4. Worker2 tries to claim — should fail
        mvc.perform(post("/api/worker/me/jobs/" + jobId + "/claim")
                        .header("X-User-Id", worker2UserId))
                .andExpect(status().isBadRequest());
    }
}
