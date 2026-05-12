package com.bonafide.portal.controller;

import com.bonafide.portal.entity.BonafideRequest;
import com.bonafide.portal.repository.BonafideRequestRepository;
import com.bonafide.portal.repository.UserRepository;
import com.bonafide.portal.repository.StudentClassRepository;
import com.bonafide.portal.repository.DepartmentRepository;
import com.bonafide.portal.entity.User;
import com.bonafide.portal.entity.StudentClass;
import com.bonafide.portal.entity.Department;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;

import java.util.List;
import java.util.UUID;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/requests")
public class BonafideRequestController {

    @Autowired
    private BonafideRequestRepository requestRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentClassRepository classRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    // 1. Submit a new Request
    @PostMapping
    public BonafideRequest createRequest(@RequestBody BonafideRequest request) {
        request.setStatus("pending");
        request.setCurrentStage("fa");
        return requestRepository.save(request);
    }

    // 2. Get ALL requests (For Admin/Dean view)
    @GetMapping
    public List<BonafideRequest> getAllRequests() {
        return requestRepository.findAll();
    }

    // 3. Get requests for a specific Student
    @GetMapping("/student/{studentId}")
    public List<BonafideRequest> getStudentRequests(@PathVariable UUID studentId) {
        return requestRepository.findByStudentId(studentId);

    }

    // 4. Approve or Reject a Request (FA/HOD/Dean action)
    // URL: PUT /api/requests/{id}/status?status=approved&role=faculty
    @PutMapping("/{requestId}/status")
    public BonafideRequest updateStatus(
            @PathVariable UUID requestId, 
            @RequestParam String status,
            @RequestParam(required = false) String role) {
        
        BonafideRequest request = requestRepository.findById(requestId)
            .orElseThrow(() -> new RuntimeException("Request not found"));
        
        if ("rejected".equalsIgnoreCase(status)) {
            request.setStatus("rejected");
            request.setCurrentStage("done");
            return requestRepository.save(request);
        }

        // status = approved flow
        // Determine next stage based on current role and student's mappings
        String nextStage = determineNextStage(request, role);
        if (nextStage == null) {
            request.setStatus("approved");
            request.setCurrentStage("done");
        } else {
            request.setStatus("pending");
            request.setCurrentStage(nextStage);
        }

        return requestRepository.save(request);
    }

    private String determineNextStage(BonafideRequest request, String role) {
        // Default progression: fa -> hod -> dean -> done
        String current = request.getCurrentStage() == null ? "fa" : request.getCurrentStage();
        // Validate mapping based on student class/department
        // If faculty advisor not mapped, still allow progression
        if ("fa".equals(current)) {
            return "hod";
        }
        if ("hod".equals(current)) {
            return "dean";
        }
        if ("dean".equals(current)) {
            return null; // final approval
        }
        // If somehow unknown, send to dean as fallback
        return "dean";
    }

    // 5. Download Bonafide Certificate PDF
    @GetMapping(value = "/{requestId}/certificate/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> downloadCertificate(@PathVariable UUID requestId) throws DocumentException {
        BonafideRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));
        User student = userRepository.findById(request.getStudentId())
                .orElse(null);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document document = new Document();
        PdfWriter.getInstance(document, baos);
        document.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
        Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 12);

        document.add(new Paragraph("BONAFIDE CERTIFICATE", titleFont));
        document.add(new Paragraph(" ", titleFont));

        document.add(new Paragraph("Request Number: " + request.getRequestNumber(), bodyFont));
        document.add(new Paragraph("Purpose: " + (request.getPurpose() == null ? "" : request.getPurpose()), bodyFont));
        document.add(new Paragraph("Proof Type: " + (request.getProofType() == null ? "" : request.getProofType()), bodyFont));
        document.add(new Paragraph("Status: " + request.getStatus(), bodyFont));
        document.add(new Paragraph("Stage: " + (request.getCurrentStage() == null ? "done" : request.getCurrentStage()), bodyFont));
        document.add(new Paragraph("Submitted On: " +
                (request.getCreatedAt() == null ? "" : request.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE)), bodyFont));

        document.add(new Paragraph(" ", bodyFont));

        if (student != null) {
            document.add(new Paragraph("Student Name: " + student.getName(), bodyFont));
            document.add(new Paragraph("Registration Number: " + (student.getRegistrationNumber() == null ? "" : student.getRegistrationNumber()), bodyFont));
            document.add(new Paragraph("Email: " + student.getEmail(), bodyFont));

            if (student.getDepartmentId() != null) {
                Department dept = departmentRepository.findById(student.getDepartmentId()).orElse(null);
                if (dept != null) {
                    document.add(new Paragraph("Department: " + dept.getName(), bodyFont));
                }
            }

            if (student.getClassId() != null) {
                StudentClass cls = classRepository.findById(student.getClassId()).orElse(null);
                if (cls != null) {
                    document.add(new Paragraph("Class: " + cls.getName(), bodyFont));
                    document.add(new Paragraph("Academic Year: " + (cls.getAcademicYear() == null ? "" : cls.getAcademicYear()), bodyFont));
                    if (cls.getSemester() != null) {
                        document.add(new Paragraph("Semester: " + cls.getSemester(), bodyFont));
                    }
                }
            }
        }

        document.add(new Paragraph(" ", bodyFont));
        document.add(new Paragraph("This is to certify that the above details are true and correct.", bodyFont));
        document.add(new Paragraph("Dean Approval: ___________________", bodyFont));

        document.close();

        byte[] pdfBytes = baos.toByteArray();
        return ResponseEntity
                .ok()
                .contentLength(pdfBytes.length)
                .header("Content-Disposition", "attachment; filename=bonafide-" + request.getRequestNumber() + ".pdf")
                .body(pdfBytes);
    }
}