package com.crewhub.api.unit.controller;

import com.crewhub.api.config.SecurityConfig;
import com.crewhub.api.entity.Assignment;
import com.crewhub.api.entity.Job;
import com.crewhub.api.entity.User;
import com.crewhub.api.entity.Worker;
import com.crewhub.api.enums.AssignmentStatus;
import com.crewhub.api.controller.AssignmentController;
import com.crewhub.api.service.AssignmentService;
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

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AssignmentController.class)
@Import(SecurityConfig.class)
@ImportAutoConfiguration({SecurityAutoConfiguration.class, ServletWebSecurityAutoConfiguration.class, JacksonAutoConfiguration.class})
class AssignmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @MockitoBean
    private AssignmentService assignmentService;

    private final UUID agencyId = UUID.randomUUID();

    private Assignment buildAssignment() {
        var a = new Assignment();
        a.setId(UUID.randomUUID());
        var job = new Job();
        job.setId(UUID.randomUUID());
        a.setJob(job);
        var worker = new Worker();
        worker.setId(UUID.randomUUID());
        a.setWorker(worker);
        var user = new User();
        user.setId(UUID.randomUUID());
        a.setAssignedBy(user);
        a.setStatus(AssignmentStatus.PENDING);
        a.setAssignedAt(Instant.now());
        return a;
    }

    @Test
    void assign() throws Exception {
        var assignment = buildAssignment();
        when(assignmentService.assign(eq(agencyId), any(), any(), any())).thenReturn(assignment);

        var body = Map.of("jobId", assignment.getJob().getId(),
                "workerId", assignment.getWorker().getId(),
                "assignedBy", assignment.getAssignedBy().getId());

        mockMvc.perform(post("/api/v1/assignments")
                        .header("X-Agency-Id", agencyId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(assignment.getId().toString()))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void respond() throws Exception {
        var assignment = buildAssignment();
        assignment.setStatus(AssignmentStatus.ACCEPTED);
        when(assignmentService.respond(eq(assignment.getId()), eq(AssignmentStatus.ACCEPTED))).thenReturn(assignment);

        mockMvc.perform(patch("/api/v1/assignments/{id}/respond", assignment.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(Map.of("status", "ACCEPTED"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));
    }

    @Test
    void listByJob() throws Exception {
        var assignment = buildAssignment();
        var jobId = assignment.getJob().getId();
        when(assignmentService.listByJob(jobId)).thenReturn(List.of(assignment));

        mockMvc.perform(get("/api/v1/assignments/job/{jobId}", jobId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(assignment.getId().toString()));
    }

    @Test
    void listByWorker() throws Exception {
        var assignment = buildAssignment();
        var workerId = assignment.getWorker().getId();
        when(assignmentService.listByWorker(workerId)).thenReturn(List.of(assignment));

        mockMvc.perform(get("/api/v1/assignments/worker/{workerId}", workerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(assignment.getId().toString()));
    }
}
