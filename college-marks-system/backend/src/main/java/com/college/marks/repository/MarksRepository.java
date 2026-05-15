package com.college.marks.repository;
import com.college.marks.entity.Marks;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MarksRepository extends JpaRepository<Marks, UUID> {
    List<Marks> findByStudentId(UUID studentId);
    List<Marks> findBySubjectId(Integer subjectId);
    Optional<Marks> findByStudentIdAndSubjectId(UUID studentId, Integer subjectId);

    @Query("SELECT m FROM Marks m WHERE m.student.registerNumber = :regNum")
    List<Marks> findByStudentRegisterNumber(@Param("regNum") String registerNumber);

    @Query("SELECT m FROM Marks m WHERE m.subject.department.id = :deptId AND m.subject.year.id = :yearId")
    List<Marks> findByDepartmentAndYear(@Param("deptId") Integer departmentId, @Param("yearId") Integer yearId);
}
