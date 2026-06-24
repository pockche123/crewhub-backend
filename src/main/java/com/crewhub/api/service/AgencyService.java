package com.crewhub.api.service;

import com.crewhub.api.entity.Agency;
import com.crewhub.api.entity.User;
import com.crewhub.api.enums.Role;
import com.crewhub.api.repository.AgencyRepository;
import com.crewhub.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AgencyService {

    private final AgencyRepository agencyRepo;
    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public Map<String, Object> register(String agencyName, String agencyEmail, String phone,
                           String ownerName, String ownerEmail, String password) {
        var agency = new Agency();
        agency.setName(agencyName);
        agency.setEmail(agencyEmail);
        agency.setPhone(phone);
        agency = agencyRepo.save(agency);

        var owner = new User();
        owner.setAgency(agency);
        owner.setName(ownerName);
        owner.setEmail(ownerEmail);
        owner.setPasswordHash(passwordEncoder.encode(password));
        owner.setRole(Role.OWNER);
        owner = userRepo.save(owner);

        return Map.of("agencyId", agency.getId(), "userId", owner.getId(), "name", agency.getName());
    }

    public Agency getById(UUID id) {
        return agencyRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Agency not found"));
    }
}
