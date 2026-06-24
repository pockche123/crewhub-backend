package com.crewhub.api.unit.service;

import com.crewhub.api.entity.Agency;
import com.crewhub.api.entity.User;
import com.crewhub.api.repository.AgencyRepository;
import com.crewhub.api.repository.UserRepository;
import com.crewhub.api.service.AgencyService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AgencyServiceTest {

    @Mock AgencyRepository agencyRepo;
    @Mock UserRepository userRepo;
    @Mock PasswordEncoder passwordEncoder;
    @InjectMocks
    AgencyService agencyService;

    @Test
    void register_savesAgencyAndUser() {
        Agency agency = new Agency();
        agency.setId(UUID.randomUUID());
        agency.setName("Agency");
        User user = new User();
        user.setId(UUID.randomUUID());
        when(agencyRepo.save(any(Agency.class))).thenReturn(agency);
        when(passwordEncoder.encode("pass")).thenReturn("hashed");
        when(userRepo.save(any(User.class))).thenReturn(user);

        var result = agencyService.register("Agency", "agency@test.com", "555", "Owner", "owner@test.com", "pass");

        assertNotNull(result);
        verify(agencyRepo).save(any(Agency.class));
        verify(userRepo).save(any(User.class));
        verify(passwordEncoder).encode("pass");
    }

    @Test
    void getById_found() {
        UUID id = UUID.randomUUID();
        Agency agency = new Agency();
        when(agencyRepo.findById(id)).thenReturn(Optional.of(agency));

        assertEquals(agency, agencyService.getById(id));
    }

    @Test
    void getById_notFound_throws() {
        UUID id = UUID.randomUUID();
        when(agencyRepo.findById(id)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> agencyService.getById(id));
    }
}
