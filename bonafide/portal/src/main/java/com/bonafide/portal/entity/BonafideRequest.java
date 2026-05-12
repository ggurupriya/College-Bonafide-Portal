package com.bonafide.portal.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "bonafide_requests")
@Data
public class BonafideRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "request_number", unique = true, nullable = false)
    private String requestNumber;

    @Column(name = "student_id", nullable = false)
    private UUID studentId; // The student requesting it

    @Column(nullable = false)
    private String purpose; // e.g., "Passport", "Bank Loan"

    @Column(name = "proof_type")
    private String proofType; // "Soft Copy", "Hard Copy"

    private String status = "pending"; // pending, approved, rejected

    // Workflow stage: fa -> hod -> dean -> done
    @Column(name = "current_stage")
    private String currentStage = "fa";

    @Column(columnDefinition = "TEXT")
    private String details;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        // Auto-generate a simple request number (e.g., REQ-171892...)
        if (requestNumber == null) {
            requestNumber = "REQ-" + System.currentTimeMillis();
        }
    }
}