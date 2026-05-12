package com.bonafide.portal.repository;

import com.bonafide.portal.entity.StudentClass;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface StudentClassRepository extends JpaRepository<StudentClass, UUID> {
}