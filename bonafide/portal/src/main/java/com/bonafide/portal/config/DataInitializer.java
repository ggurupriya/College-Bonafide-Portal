package com.bonafide.portal.config;

import com.bonafide.portal.entity.Department;
import com.bonafide.portal.entity.StudentClass;
import com.bonafide.portal.entity.User;
import com.bonafide.portal.entity.BonafideRequest;
import com.bonafide.portal.repository.DepartmentRepository;
import com.bonafide.portal.repository.StudentClassRepository;
import com.bonafide.portal.repository.UserRepository;
import com.bonafide.portal.repository.BonafideRequestRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class DataInitializer implements CommandLineRunner {

    private final DepartmentRepository departmentRepository;
    private final StudentClassRepository classRepository;
    private final UserRepository userRepository;
    private final BonafideRequestRepository requestRepository;

    public DataInitializer(DepartmentRepository departmentRepository,
                           StudentClassRepository classRepository,
                           UserRepository userRepository,
                           BonafideRequestRepository requestRepository) {
        this.departmentRepository = departmentRepository;
        this.classRepository = classRepository;
        this.userRepository = userRepository;
        this.requestRepository = requestRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // 1. Get or Create Department (CSE)
        Department dept = departmentRepository.findAll().stream().findFirst().orElse(null);
        if (dept == null) {
            dept = new Department();
            dept.setName("Computer Science and Engineering");
            dept.setCode("CSE");
            dept.setDescription("Department of Computer Science and Engineering");
            dept = departmentRepository.save(dept);
        }

        // ==========================================
        // EXISTING DEMO DATA (CSE A)
        // ==========================================
        StudentClass sclassA = findOrCreateClass("CSE A", dept.getId(), "2024-2025", 5);
        createUserIfNotFound("student1@srmist.edu.in", "Student One", "studentpass", "student", dept.getId(), sclassA.getId(), "RA2111003010001");
        // (Keeping your old demo users as requested...)


        // ==========================================
        // NEW REQUESTED DATA (CSE IOT)
        // ==========================================

        // 2. Create Class: CSE IOT
        StudentClass classIoT = findOrCreateClass("CSE IOT", dept.getId(), "2024-2025", 5);

        // 3. Create Specific Faculty (FA) for CSE IOT
        User faIoT = createUserIfNotFound(
            "su8821@srmist.edu.in", 
            "Faculty IOT", 
            "8821pass", 
            "faculty", 
            dept.getId(), 
            null, 
            null
        );

        // Assign FA to Class
        if (faIoT != null && classIoT.getFacultyAdvisorId() == null) {
            classIoT.setFacultyAdvisorId(faIoT.getId());
            classRepository.save(classIoT);
        }

        // 4. Create HOD
        createUserIfNotFound(
            "ur8751@srmist.edu.in", 
            "HOD CSE", 
            "8751pass", // Assuming password based on your pattern
            "hod", 
            dept.getId(), 
            null, 
            null
        );

        // 5. Create Dean
        createUserIfNotFound(
            "deanrmp@srmist.edu.in", 
            "Dean RMP", 
            "deanpass", 
            "dean", 
            null, 
            null, 
            null
        );

        // 6. Create the 3 Specific Students (Linked to CSE IOT)
        // Password for all: "3876pass"
        String commonPass = "3876pass";

        createUserIfNotFound("gg3876@srmist.edu.in", "Ganesh G", commonPass, "student", dept.getId(), classIoT.getId(), "RA2111026010001");
        createUserIfNotFound("pr0696@srmist.edu.in", "Priya R", commonPass, "student", dept.getId(), classIoT.getId(), "RA2111026010002");
        createUserIfNotFound("hk5598@srmist.edu.in", "Harish K", commonPass, "student", dept.getId(), classIoT.getId(), "RA2111026010003");
        
        System.out.println("✅ Database seeding completed successfully!");
    }

    // Helper to keep code clean
    private StudentClass findOrCreateClass(String name, UUID deptId, String academicYear, int semester) {
        Optional<StudentClass> existing = classRepository.findAll().stream()
                .filter(c -> c.getName().equalsIgnoreCase(name))
                .findFirst();
        if (existing.isPresent()) return existing.get();

        StudentClass newClass = new StudentClass();
        newClass.setName(name);
        newClass.setDepartmentId(deptId);
        newClass.setAcademicYear(academicYear);
        newClass.setSemester(semester);
        return classRepository.save(newClass);
    }

    private User createUserIfNotFound(String email, String name, String password, String role, UUID deptId, UUID classId, String regNo) {
        Optional<User> existing = userRepository.findAll().stream()
                .filter(u -> email.equalsIgnoreCase(u.getEmail()))
                .findFirst();
        if (existing.isPresent()) {
            return existing.get();
        }

        User user = new User();
        user.setEmail(email);
        user.setName(name);
        user.setPasswordHash(password); 
        user.setRole(role);
        user.setDepartmentId(deptId);
        user.setClassId(classId);
        user.setRegistrationNumber(regNo);
        return userRepository.save(user);
    }
}