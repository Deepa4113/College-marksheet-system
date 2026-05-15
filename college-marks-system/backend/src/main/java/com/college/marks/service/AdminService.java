package com.college.marks.service;

import com.college.marks.entity.*;
import com.college.marks.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;
    private final YearRepository yearRepository;
    private final SubjectRepository subjectRepository;
    private final PasswordEncoder passwordEncoder;

    // ===== TEACHER MANAGEMENT =====

    @Transactional
    public Teacher addTeacher(String teacherId, String name, LocalDate dob,
                               String email, Integer departmentId, String password) {
        if (teacherRepository.findByTeacherId(teacherId).isPresent()) {
            throw new RuntimeException("Teacher ID already exists: " + teacherId);
        }

        Department dept = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new RuntimeException("Department not found: " + departmentId));

        Teacher teacher = new Teacher();
        teacher.setTeacherId(teacherId);
        teacher.setName(name);
        teacher.setDateOfBirth(dob);
        teacher.setEmail(email);
        teacher.setDepartment(dept);
        teacher.setPasswordHash(passwordEncoder.encode(password));
        teacher.setIsActive(true);

        return teacherRepository.save(teacher);
    }

    public List<Teacher> getAllTeachers() {
        return teacherRepository.findByIsActiveTrue();
    }

    @Transactional
    public Teacher updateTeacher(UUID id, String name, String email,
                                  Integer departmentId, Boolean isActive) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        if (name != null)         teacher.setName(name);
        if (email != null)        teacher.setEmail(email);
        if (isActive != null)     teacher.setIsActive(isActive);
        if (departmentId != null) {
            Department dept = departmentRepository.findById(departmentId)
                    .orElseThrow(() -> new RuntimeException("Department not found"));
            teacher.setDepartment(dept);
        }
        return teacherRepository.save(teacher);
    }

    @Transactional
    public void deactivateTeacher(UUID id) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
        teacher.setIsActive(false);
        teacherRepository.save(teacher);
    }

    // ===== STUDENT MANAGEMENT =====

    @Transactional
    public Student addStudent(String registerNumber, String name, LocalDate dob,
                               Integer departmentId, Integer yearId) {
        if (studentRepository.findByRegisterNumber(registerNumber).isPresent()) {
            throw new RuntimeException("Register number already exists: " + registerNumber);
        }

        Department dept = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new RuntimeException("Department not found: " + departmentId));
        Year year = yearRepository.findById(yearId)
                .orElseThrow(() -> new RuntimeException("Year not found: " + yearId));

        Student student = new Student();
        student.setRegisterNumber(registerNumber);
        student.setName(name);
        student.setDateOfBirth(dob);
        student.setDepartment(dept);
        student.setYear(year);
        student.setIsActive(true);

        return studentRepository.save(student);
    }

    public List<Student> getAllStudents() {
        return studentRepository.findByIsActiveTrue();
    }

    public List<Student> getStudentsByDeptAndYear(Integer departmentId, Integer yearId) {
        return studentRepository.findByDepartmentIdAndYearId(departmentId, yearId);
    }

    @Transactional
    public Student updateStudent(UUID id, String name, Integer departmentId, Integer yearId) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        if (name != null) student.setName(name);
        if (departmentId != null) {
            Department dept = departmentRepository.findById(departmentId)
                    .orElseThrow(() -> new RuntimeException("Department not found"));
            student.setDepartment(dept);
        }
        if (yearId != null) {
            Year year = yearRepository.findById(yearId)
                    .orElseThrow(() -> new RuntimeException("Year not found"));
            student.setYear(year);
        }
        return studentRepository.save(student);
    }

    // ===== SUBJECT MANAGEMENT =====

    @Transactional
    public Subject addSubject(String code, String name, Integer departmentId,
                               Integer yearId, Integer credits) {
        if (subjectRepository.findByCode(code).isPresent()) {
            throw new RuntimeException("Subject code already exists: " + code);
        }

        Department dept = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new RuntimeException("Department not found"));
        Year year = yearRepository.findById(yearId)
                .orElseThrow(() -> new RuntimeException("Year not found"));

        Subject subject = new Subject();
        subject.setCode(code);
        subject.setName(name);
        subject.setDepartment(dept);
        subject.setYear(year);
        subject.setCredits(credits != null ? credits : 3);

        return subjectRepository.save(subject);
    }

    public List<Subject> getSubjectsByDeptAndYear(Integer departmentId, Integer yearId) {
        return subjectRepository.findByDepartmentIdAndYearId(departmentId, yearId);
    }

    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    public List<Year> getAllYears() {
        return yearRepository.findAll();
    }
}
