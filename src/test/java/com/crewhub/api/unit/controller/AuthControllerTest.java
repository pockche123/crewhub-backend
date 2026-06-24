package com.crewhub.api.unit.controller;

import com.crewhub.api.config.SecurityConfig;
import com.crewhub.api.entity.Agency;
import com.crewhub.api.controller.AuthController;
import com.crewhub.api.service.AgencyService;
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

import java.util.Map;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
@ImportAutoConfiguration({SecurityAutoConfiguration.class, ServletWebSecurityAutoConfiguration.class, JacksonAutoConfiguration.class})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @MockitoBean
    private AgencyService agencyService;

    @Test
    void register() throws Exception {
        var agencyId = UUID.randomUUID();
        var userId = UUID.randomUUID();

        when(agencyService.register(anyString(), anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(Map.of("agencyId", agencyId, "userId", userId, "name", "Test Agency"));

        var body = Map.of("agencyName", "Test Agency", "agencyEmail", "a@test.com",
                "phone", "555", "ownerName", "Owner", "ownerEmail", "o@test.com", "password", "pass123");

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.agencyId").value(agencyId.toString()))
                .andExpect(jsonPath("$.name").value("Test Agency"));
    }
}
