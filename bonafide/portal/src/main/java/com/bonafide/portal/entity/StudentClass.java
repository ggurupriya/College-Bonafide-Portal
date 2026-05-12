package com.bonafide.portal.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "classes", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"department_id", "name", "academic_year"})
})
@Data
public class StudentClass {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name; // e.g., "CSE-A"

    @Column(name = "department_id", nullable = false)
    private UUID departmentId;

    @Column(name = "faculty_advisor_id")
    private UUID facultyAdvisorId;

    @Column(name = "academic_year")
    private String academicYear; // e.g., "2024-2025"

    private Integer semester;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}