package com.crewhub.api.unit.controller;

import com.crewhub.api.config.SecurityConfig;
import com.crewhub.api.entity.Worker;
import com.crewhub.api.enums.WorkerStatus;
import com.crewhub.api.controller.WorkerController;
import com.crewhub.api.service.WorkerService;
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
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WorkerController.class)
@Import(SecurityConfig.class)
@ImportAutoConfiguration({SecurityAutoConfiguration.class, ServletWebSecurityAutoConfiguration.class, JacksonAutoConfiguration.class})
class WorkerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @MockitoBean
    private WorkerService workerService;

    private final UUID agencyId = UUID.randomUUID();

    private Worker buildWorker() {
        var w = new Worker();
        w.setId(UUID.randomUUID());
        w.setName("John");
        w.setPhone("123");
        w.setEmail("john@test.com");
        w.setSkills(List.of("driving"));
        w.setStatus(WorkerStatus.ACTIVE);
        w.setCreatedAt(Instant.now());
        return w;
    }

    @Test
    void createWorker() throws Exception {
        var worker = buildWorker();
        when(workerService.create(eq(agencyId), anyString(), anyString(), anyString(), anyList(), anyString())).thenReturn(worker);

        mockMvc.perform(post("/api/v1/workers")
                        .header("X-Agency-Id", agencyId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(Map.of("name", "John", "phone", "123", "email", "john@test.com", "skills", List.of("driving"), "password", "password123"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(worker.getId().toString()))
                .andExpect(jsonPath("$.name").value("John"));
    }

    @Test
    void listWorkers() throws Exception {
        when(workerService.listByAgency(agencyId)).thenReturn(List.of(buildWorker()));

        mockMvc.perform(get("/api/v1/workers").header("X-Agency-Id", agencyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("John"));
    }

    @Test
    void findAvailable() throws Exception {
        when(workerService.findAvailable(eq(agencyId), eq(LocalDate.of(2024, 1, 1)))).thenReturn(List.of(buildWorker()));

        mockMvc.perform(get("/api/v1/workers/available")
                        .header("X-Agency-Id", agencyId)
                        .param("date", "2024-01-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));
    }

    @Test
    void getById() throws Exception {
        var worker = buildWorker();
        when(workerService.getById(worker.getId())).thenReturn(worker);

        mockMvc.perform(get("/api/v1/workers/{id}", worker.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(worker.getId().toString()));
    }
}
