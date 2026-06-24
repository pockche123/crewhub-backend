package com.crewhub.api.unit.controller;

import com.crewhub.api.config.SecurityConfig;
import com.crewhub.api.entity.Client;
import com.crewhub.api.enums.ClientStatus;
import com.crewhub.api.controller.ClientController;
import com.crewhub.api.service.ClientService;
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

@WebMvcTest(ClientController.class)
@Import(SecurityConfig.class)
@ImportAutoConfiguration({SecurityAutoConfiguration.class, ServletWebSecurityAutoConfiguration.class, JacksonAutoConfiguration.class})
class ClientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @MockitoBean
    private ClientService clientService;

    private final UUID agencyId = UUID.randomUUID();

    private Client buildClient() {
        var c = new Client();
        c.setId(UUID.randomUUID());
        c.setName("Acme");
        c.setCompany("Acme Corp");
        c.setEmail("acme@test.com");
        c.setPhone("555");
        c.setStatus(ClientStatus.ACTIVE);
        c.setCreatedAt(Instant.now());
        return c;
    }

    @Test
    void createClient() throws Exception {
        var client = buildClient();
        when(clientService.create(eq(agencyId), anyString(), anyString(), anyString(), anyString())).thenReturn(client);

        mockMvc.perform(post("/api/v1/clients")
                        .header("X-Agency-Id", agencyId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(Map.of("name", "Acme", "company", "Acme Corp", "email", "acme@test.com", "phone", "555"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(client.getId().toString()))
                .andExpect(jsonPath("$.company").value("Acme Corp"));
    }

    @Test
    void listClients() throws Exception {
        when(clientService.listByAgency(agencyId)).thenReturn(List.of(buildClient()));

        mockMvc.perform(get("/api/v1/clients").header("X-Agency-Id", agencyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Acme"));
    }

    @Test
    void getById() throws Exception {
        var client = buildClient();
        when(clientService.getById(client.getId())).thenReturn(client);

        mockMvc.perform(get("/api/v1/clients/{id}", client.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(client.getId().toString()));
    }
}
