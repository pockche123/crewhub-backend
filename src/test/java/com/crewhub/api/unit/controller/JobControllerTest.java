package com.crewhub.api.unit.controller;

import com.crewhub.api.config.SecurityConfig;
import com.crewhub.api.entity.Client;
import com.crewhub.api.entity.Job;
import com.crewhub.api.entity.Site;
import com.crewhub.api.enums.AssignmentMode;
import com.crewhub.api.enums.JobStatus;
import com.crewhub.api.controller.JobController;
import com.crewhub.api.service.JobService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration;
import org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration;
import org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(JobController.class)
@Import(SecurityConfig.class)
@ImportAutoConfiguration({SecurityAutoConfiguration.class, ServletWebSecurityAutoConfiguration.class, JacksonAutoConfiguration.class})
class JobControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @MockitoBean
    private JobService jobService;

    private final UUID agencyId = UUID.randomUUID();

    private Job buildJob() {
        var j = new Job();
        j.setId(UUID.randomUUID());
        var client = new Client();
        client.setId(UUID.randomUUID());
        j.setClient(client);
        var site = new Site();
        site.setId(UUID.randomUUID());
        j.setSite(site);
        j.setTitle("Warehouse");
        j.setDescription("Loading");
        j.setRequiredSkills(List.of("lifting"));
        j.setScheduledDate(LocalDate.of(2024, 1, 15));
        j.setStartTime(LocalTime.of(9, 0));
        j.setEndTime(LocalTime.of(17, 0));
        j.setPay(BigDecimal.valueOf(150));
        j.setSlotsNeeded(3);
        j.setAssignmentMode(AssignmentMode.DIRECT);
        j.setStatus(JobStatus.OPEN);
        j.setCreatedAt(Instant.now());
        return j;
    }

    @Test
    void createJob() throws Exception {
        var job = buildJob();
        when(jobService.create(eq(agencyId), any(), any(), anyString(), anyString(), anyList(), any(), any(), any(), any(), anyInt(), any())).thenReturn(job);

        var body = Map.of("clientId", job.getClient().getId(), "siteId", job.getSite().getId(),
                "title", "Warehouse", "description", "Loading", "requiredSkills", List.of("lifting"),
                "scheduledDate", "2024-01-15", "startTime", "09:00", "endTime", "17:00",
                "pay", 150, "slotsNeeded", 3);

        mockMvc.perform(post("/api/v1/jobs")
                        .header("X-Agency-Id", agencyId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Warehouse"))
                .andExpect(jsonPath("$.status").value("OPEN"));
    }

    @Test
    void listJobs() throws Exception {
        when(jobService.listByAgency(agencyId)).thenReturn(List.of(buildJob()));

        mockMvc.perform(get("/api/v1/jobs").header("X-Agency-Id", agencyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Warehouse"));
    }

    @Test
    void listJobsByStatus() throws Exception {
        when(jobService.listByStatus(agencyId, JobStatus.OPEN)).thenReturn(List.of(buildJob()));

        mockMvc.perform(get("/api/v1/jobs").header("X-Agency-Id", agencyId).param("status", "OPEN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("OPEN"));
    }

    @Test
    void getById() throws Exception {
        var job = buildJob();
        when(jobService.getById(job.getId())).thenReturn(job);

        mockMvc.perform(get("/api/v1/jobs/{id}", job.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(job.getId().toString()));
    }

    @Test
    void updateStatus() throws Exception {
        var job = buildJob();
        job.setStatus(JobStatus.ASSIGNED);
        when(jobService.updateStatus(eq(job.getId()), eq(JobStatus.ASSIGNED))).thenReturn(job);

        mockMvc.perform(patch("/api/v1/jobs/{id}/status", job.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(Map.of("status", "ASSIGNED"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ASSIGNED"));
    }
}
