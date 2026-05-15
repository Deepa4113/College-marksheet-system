package com.college.marks.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "marks",
    uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "subject_id"}))
@Data
@NoArgsConstructor
public class Marks {

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "teacher_id")
    private Teacher teacher;

    @Column(precision = 5, scale = 2)
    private BigDecimal internal1 = BigDecimal.ZERO;

    @Column(precision = 5, scale = 2)
    private BigDecimal internal2 = BigDecimal.ZERO;

    @Column(precision = 5, scale = 2)
    private BigDecimal internal3 = BigDecimal.ZERO;

    @Column(precision = 5, scale = 2)
    private BigDecimal practical = BigDecimal.ZERO;

    @Column(name = "semester_exam", precision = 5, scale = 2)
    private BigDecimal semesterExam = BigDecimal.ZERO;

    // Computed by DB - read only
    @Column(insertable = false, updatable = false, precision = 5, scale = 2)
    private BigDecimal total;

    @Column(length = 5)
    private String grade;

    private String remarks;

    @Column(name = "entered_at")
    private LocalDateTime enteredAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Compute grade based on total (out of 100 typical)
    public void computeGrade() {
        BigDecimal maxInternal = new BigDecimal("75");
        BigDecimal maxSemester = new BigDecimal("100");
        // internal max 25 each x3 = 75, practical max 25, semester max 75 (example)
        BigDecimal tot = internal1.add(internal2).add(internal3).add(practical).add(semesterExam);
        if (tot.compareTo(new BigDecimal("90")) >= 0) this.grade = "O";
        else if (tot.compareTo(new BigDecimal("80")) >= 0) this.grade = "A+";
        else if (tot.compareTo(new BigDecimal("70")) >= 0) this.grade = "A";
        else if (tot.compareTo(new BigDecimal("60")) >= 0) this.grade = "B+";
        else if (tot.compareTo(new BigDecimal("50")) >= 0) this.grade = "B";
        else if (tot.compareTo(new BigDecimal("40")) >= 0) this.grade = "C";
        else this.grade = "F";
    }
}
