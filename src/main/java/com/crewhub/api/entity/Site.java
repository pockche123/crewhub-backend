package com.crewhub.api.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;

@Entity
@Table(name = "sites")
@Data
@NoArgsConstructor
public class Site {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String address;

    @Column(name = "access_notes")
    private String accessNotes;

    @PrePersist
    void onCreate() {
        if (id == null) id = UUID.randomUUID();
    }
}
