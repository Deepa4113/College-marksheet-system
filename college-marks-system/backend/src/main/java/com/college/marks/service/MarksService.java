package com.college.marks.service;

import com.college.marks.entity.*;
import com.college.marks.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MarksService {

    private final MarksRepository marksRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;

    @Transactional
    public Marks enterMarks(UUID studentId, Integer subjectId, UUID teacherId,
                             BigDecimal internal1, BigDecimal internal2,
                             BigDecimal internal3, BigDecimal practical,
                             BigDecimal semesterExam, String remarks) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        Marks marks = marksRepository.findByStudentIdAndSubjectId(studentId, subjectId)
                .orElse(new Marks());

        marks.setStudent(student);
        marks.setSubject(subject);
        marks.setTeacher(teacher);
        marks.setInternal1(internal1 != null ? internal1 : BigDecimal.ZERO);
        marks.setInternal2(internal2 != null ? internal2 : BigDecimal.ZERO);
        marks.setInternal3(internal3 != null ? internal3 : BigDecimal.ZERO);
        marks.setPractical(practical != null ? practical : BigDecimal.ZERO);
        marks.setSemesterExam(semesterExam != null ? semesterExam : BigDecimal.ZERO);
        marks.setRemarks(remarks);
        marks.computeGrade();

        return marksRepository.save(marks);
    }

    @Transactional
    public List<Marks> enterBulkMarks(Integer subjectId, UUID teacherId,
                                       List<BulkEntry> entries) {
        return entries.stream()
                .map(e -> enterMarks(e.studentId(), subjectId, teacherId,
                        e.internal1(), e.internal2(), e.internal3(),
                        e.practical(), e.semesterExam(), e.remarks()))
                .toList();
    }

    public List<Marks> getMarksByStudent(UUID studentId) {
        return marksRepository.findByStudentId(studentId);
    }

    public List<Marks> getMarksByStudentRegNumber(String regNumber) {
        return marksRepository.findByStudentRegisterNumber(regNumber);
    }

    public List<Marks> getMarksBySubject(Integer subjectId) {
        return marksRepository.findBySubjectId(subjectId);
    }

    public List<Marks> getMarksByDeptAndYear(Integer departmentId, Integer yearId) {
        return marksRepository.findByDepartmentAndYear(departmentId, yearId);
    }

    public record BulkEntry(
            UUID studentId,
            BigDecimal internal1,
            BigDecimal internal2,
            BigDecimal internal3,
            BigDecimal practical,
            BigDecimal semesterExam,
            String remarks
    ) {}
}
