package com.college.marks.controller;

import com.college.marks.entity.*;
import com.college.marks.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    // ===== Departments & Years (public for dropdowns) =====

    @GetMapping("/departments")
    public ResponseEntity<?> getDepartments() {
        return ok(adminService.getAllDepartments());
    }

    @GetMapping("/years")
    public ResponseEntity<?> getYears() {
        return ok(adminService.getAllYears());
    }

    // ===== Teacher CRUD =====

    @PostMapping("/teachers")
    public ResponseEntity<?> addTeacher(@RequestBody Map<String, Object> req) {
        try {
            Teacher teacher = adminService.addTeacher(
                    (String) req.get("teacherId"),
                    (String) req.get("name"),
                    LocalDate.parse((String) req.get("dateOfBirth")),
                    (String) req.get("email"),
                    ((Number) req.get("departmentId")).intValue(),
                    (String) req.get("password")
            );
            return ok(teacherToMap(teacher));
        } catch (Exception e) {
            return error(e.getMessage());
        }
    }

    @GetMapping("/teachers")
    public ResponseEntity<?> getAllTeachers() {
        return ok(adminService.getAllTeachers().stream().map(this::teacherToMap).toList());
    }

    @PutMapping("/teachers/{id}")
    public ResponseEntity<?> updateTeacher(@PathVariable UUID id,
                                            @RequestBody Map<String, Object> req) {
        try {
            Integer deptId = req.get("departmentId") != null ?
                    ((Number) req.get("departmentId")).intValue() : null;
            Boolean active = req.get("isActive") != null ?
                    (Boolean) req.get("isActive") : null;

            Teacher updated = adminService.updateTeacher(id,
                    (String) req.get("name"),
                    (String) req.get("email"),
                    deptId, active);
            return ok(teacherToMap(updated));
        } catch (Exception e) {
            return error(e.getMessage());
        }
    }

    @DeleteMapping("/teachers/{id}")
    public ResponseEntity<?> deactivateTeacher(@PathVariable UUID id) {
        try {
            adminService.deactivateTeacher(id);
            return ok("Teacher deactivated");
        } catch (Exception e) {
            return error(e.getMessage());
        }
    }

    // ===== Student CRUD =====

    @PostMapping("/students")
    public ResponseEntity<?> addStudent(@RequestBody Map<String, Object> req) {
        try {
            Student student = adminService.addStudent(
                    (String) req.get("registerNumber"),
                    (String) req.get("name"),
                    LocalDate.parse((String) req.get("dateOfBirth")),
                    ((Number) req.get("departmentId")).intValue(),
                    ((Number) req.get("yearId")).intValue()
            );
            return ok(studentToMap(student));
        } catch (Exception e) {
            return error(e.getMessage());
        }
    }

    @GetMapping("/students")
    public ResponseEntity<?> getAllStudents(
            @RequestParam(required = false) Integer departmentId,
            @RequestParam(required = false) Integer yearId) {
        List<Student> students;
        if (departmentId != null && yearId != null) {
            students = adminService.getStudentsByDeptAndYear(departmentId, yearId);
        } else {
            students = adminService.getAllStudents();
        }
        return ok(students.stream().map(this::studentToMap).toList());
    }

    @PutMapping("/students/{id}")
    public ResponseEntity<?> updateStudent(@PathVariable UUID id,
                                            @RequestBody Map<String, Object> req) {
        try {
            Integer deptId = req.get("departmentId") != null ?
                    ((Number) req.get("departmentId")).intValue() : null;
            Integer yearId = req.get("yearId") != null ?
                    ((Number) req.get("yearId")).intValue() : null;

            Student updated = adminService.updateStudent(id, (String) req.get("name"), deptId, yearId);
            return ok(studentToMap(updated));
        } catch (Exception e) {
            return error(e.getMessage());
        }
    }

    // ===== Subject Management =====

    @PostMapping("/subjects")
    public ResponseEntity<?> addSubject(@RequestBody Map<String, Object> req) {
        try {
            Integer credits = req.get("credits") != null ? ((Number) req.get("credits")).intValue() : 3;
            Subject subject = adminService.addSubject(
                    (String) req.get("code"),
                    (String) req.get("name"),
                    ((Number) req.get("departmentId")).intValue(),
                    ((Number) req.get("yearId")).intValue(),
                    credits
            );
            return ok(subjectToMap(subject));
        } catch (Exception e) {
            return error(e.getMessage());
        }
    }

    @GetMapping("/subjects")
    public ResponseEntity<?> getSubjects(
            @RequestParam(required = false) Integer departmentId,
            @RequestParam(required = false) Integer yearId) {
        List<Subject> subjects = adminService.getSubjectsByDeptAndYear(departmentId, yearId);
        return ok(subjects.stream().map(this::subjectToMap).toList());
    }

    // ===== Helpers =====

    private Map<String, Object> teacherToMap(Teacher t) {
        return Map.of(
                "id",           t.getId().toString(),
                "teacherId",    t.getTeacherId(),
                "name",         t.getName(),
                "dateOfBirth",  t.getDateOfBirth().toString(),
                "email",        t.getEmail() != null ? t.getEmail() : "",
                "department",   t.getDepartment() != null ? t.getDepartment().getName() : "",
                "departmentId", t.getDepartment() != null ? t.getDepartment().getId() : 0,
                "isActive",     t.getIsActive()
        );
    }

    private Map<String, Object> studentToMap(Student s) {
        return Map.of(
                "id",             s.getId().toString(),
                "registerNumber", s.getRegisterNumber(),
                "name",           s.getName(),
                "dateOfBirth",    s.getDateOfBirth().toString(),
                "department",     s.getDepartment() != null ? s.getDepartment().getName() : "",
                "departmentId",   s.getDepartment() != null ? s.getDepartment().getId() : 0,
                "year",           s.getYear() != null ? s.getYear().getLabel() : "",
                "yearId",         s.getYear() != null ? s.getYear().getId() : 0
        );
    }

    private Map<String, Object> subjectToMap(Subject sub) {
        return Map.of(
                "id",           sub.getId(),
                "code",         sub.getCode(),
                "name",         sub.getName(),
                "department",   sub.getDepartment() != null ? sub.getDepartment().getName() : "",
                "departmentId", sub.getDepartment() != null ? sub.getDepartment().getId() : 0,
                "year",         sub.getYear() != null ? sub.getYear().getLabel() : "",
                "yearId",       sub.getYear() != null ? sub.getYear().getId() : 0,
                "credits",      sub.getCredits()
        );
    }

    private ResponseEntity<Map<String, Object>> ok(Object data) {
        return ResponseEntity.ok(Map.of("success", true, "data", data));
    }

    private ResponseEntity<Map<String, Object>> error(String msg) {
        return ResponseEntity.badRequest().body(Map.of("success", false, "message", msg));
    }
}
