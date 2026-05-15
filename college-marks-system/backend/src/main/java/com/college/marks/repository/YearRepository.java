package com.college.marks.repository;
import com.college.marks.entity.Year;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface YearRepository extends JpaRepository<Year, Integer> {
    Optional<Year> findByYearNumber(Integer yearNumber);
}
