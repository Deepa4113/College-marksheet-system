package com.college.marks.repository;
import com.college.marks.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudentRepository extends JpaRepository<Student, UUID> {
    Optional<Student> findByRegisterNumber(String registerNumber);
    List<Student> findByDepartmentIdAndYearId(Integer departmentId, Integer yearId);
    List<Student> findByDepartmentId(Integer departmentId);
    List<Student> findByYearId(Integer yearId);
    List<Student> findByIsActiveTrue();
}
