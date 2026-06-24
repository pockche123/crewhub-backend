package com.crewhub.api.unit.service;

import com.crewhub.api.entity.Client;
import com.crewhub.api.repository.ClientRepository;
import com.crewhub.api.service.ClientService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock ClientRepository clientRepo;
    @InjectMocks ClientService clientService;

    @Test
    void create_savesAndReturnsClient() {
        UUID agencyId = UUID.randomUUID();
        Client client = new Client();
        when(clientRepo.save(any(Client.class))).thenReturn(client);

        Client result = clientService.create(agencyId, "Acme", "Acme Corp", "acme@test.com", "555");

        assertNotNull(result);
        verify(clientRepo).save(any(Client.class));
    }

    @Test
    void listByAgency_returnsList() {
        UUID agencyId = UUID.randomUUID();
        List<Client> clients = List.of(new Client());
        when(clientRepo.findByAgencyId(agencyId)).thenReturn(clients);

        assertEquals(1, clientService.listByAgency(agencyId).size());
    }

    @Test
    void getById_found() {
        UUID id = UUID.randomUUID();
        Client client = new Client();
        when(clientRepo.findById(id)).thenReturn(Optional.of(client));

        assertEquals(client, clientService.getById(id));
    }

    @Test
    void getById_notFound_throws() {
        UUID id = UUID.randomUUID();
        when(clientRepo.findById(id)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> clientService.getById(id));
    }
}
