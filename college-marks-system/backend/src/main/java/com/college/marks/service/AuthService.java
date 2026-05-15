package com.college.marks.service;

import com.college.marks.entity.*;
import com.college.marks.repository.*;
import com.college.marks.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AdminRepository adminRepository;
    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public Map<String, Object> login(String username, String password, String role) {
        return switch (role.toUpperCase()) {
            case "ADMIN"   -> loginAdmin(username, password);
            case "TEACHER" -> loginTeacher(username, password);
            case "STUDENT" -> loginStudent(username, password);
            default        -> throw new RuntimeException("Invalid role: " + role);
        };
    }

    private Map<String, Object> loginAdmin(String email, String password) {
        Admin admin = adminRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        if (!passwordEncoder.matches(password, admin.getPasswordHash())) {
            throw new RuntimeException("Invalid credentials");
        }

        String token = jwtUtil.generateToken(admin.getId().toString(), "ADMIN", admin.getName());
        return buildResponse(token, "ADMIN", admin.getName(), admin.getId().toString(), Map.of(
                "email", admin.getEmail()
        ));
    }

    private Map<String, Object> loginTeacher(String teacherId, String password) {
        Teacher teacher = teacherRepository.findByTeacherId(teacherId)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        if (!teacher.getIsActive()) throw new RuntimeException("Account is deactivated");
        if (!passwordEncoder.matches(password, teacher.getPasswordHash())) {
            throw new RuntimeException("Invalid credentials");
        }

        String token = jwtUtil.generateToken(teacher.getId().toString(), "TEACHER", teacher.getName());
        return buildResponse(token, "TEACHER", teacher.getName(), teacher.getId().toString(), Map.of(
                "teacherId",   teacher.getTeacherId(),
                "department",  teacher.getDepartment() != null ? teacher.getDepartment().getName() : ""
        ));
    }

    private Map<String, Object> loginStudent(String registerNumber, String dobStr) {
        Student student = studentRepository.findByRegisterNumber(registerNumber)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        if (!student.getIsActive()) throw new RuntimeException("Account is deactivated");

        // Student authenticates with DOB as password
        LocalDate dob = LocalDate.parse(dobStr, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        if (!student.getDateOfBirth().equals(dob)) {
            throw new RuntimeException("Invalid credentials");
        }

        String token = jwtUtil.generateToken(student.getId().toString(), "STUDENT", student.getName());
        return buildResponse(token, "STUDENT", student.getName(), student.getId().toString(), Map.of(
                "registerNumber", student.getRegisterNumber(),
                "department",     student.getDepartment() != null ? student.getDepartment().getName() : "",
                "year",           student.getYear() != null ? student.getYear().getLabel() : ""
        ));
    }

    private Map<String, Object> buildResponse(String token, String role, String name, String id, Map<String, String> profile) {
        Map<String, Object> res = new HashMap<>();
        res.put("token",   token);
        res.put("role",    role);
        res.put("name",    name);
        res.put("id",      id);
        res.put("profile", profile);
        return res;
    }
}
