package com.bonafide.portal.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "departments")
@Data
public class Department {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name; // e.g., "Computer Science"

    @Column(nullable = false, unique = true)
    private String code; // e.g., "CSE"

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "hod_id")
    private UUID hodId; // Link to the HOD User

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}