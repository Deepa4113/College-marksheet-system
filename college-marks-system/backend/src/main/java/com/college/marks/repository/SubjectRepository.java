package com.college.marks.repository;
import com.college.marks.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SubjectRepository extends JpaRepository<Subject, Integer> {
    List<Subject> findByDepartmentIdAndYearId(Integer departmentId, Integer yearId);
    List<Subject> findByDepartmentId(Integer departmentId);
    Optional<Subject> findByCode(String code);
}
