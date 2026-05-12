package com.bonafide.portal.repository;

import com.bonafide.portal.entity.BonafideRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
import java.util.List;

public interface BonafideRequestRepository extends JpaRepository<BonafideRequest, UUID> {
    // Find all requests by a specific student
    List<BonafideRequest> findByStudentId(UUID studentId);
}