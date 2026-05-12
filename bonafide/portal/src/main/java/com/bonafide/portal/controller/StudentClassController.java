package com.bonafide.portal.controller;

import com.bonafide.portal.entity.StudentClass;
import com.bonafide.portal.repository.StudentClassRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/classes")
public class StudentClassController {
    @Autowired
    private StudentClassRepository classRepository;

    @PostMapping
    public StudentClass createClass(@RequestBody StudentClass sClass) {
        return classRepository.save(sClass);
    }

    @GetMapping
    public List<StudentClass> getAllClasses() {
        return classRepository.findAll();
    }
}