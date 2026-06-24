package com.crewhub.api.service;

import com.crewhub.api.entity.Client;
import com.crewhub.api.repository.AgencyRepository;
import com.crewhub.api.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClientRepository clientRepo;
    private final AgencyRepository agencyRepo;

    public Client create(UUID agencyId, String name, String company, String email, String phone) {
        var client = new Client();
        client.setAgency(agencyRepo.getReferenceById(agencyId));
        client.setName(name);
        client.setCompany(company);
        client.setEmail(email);
        client.setPhone(phone);
        return clientRepo.save(client);
    }

    public List<Client> listByAgency(UUID agencyId) {
        return clientRepo.findByAgencyId(agencyId);
    }

    public Client getById(UUID id) {
        return clientRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Client not found"));
    }
}
