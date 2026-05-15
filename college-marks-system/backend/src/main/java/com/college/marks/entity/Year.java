package com.college.marks.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "years")
@Data
public class Year {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "year_number", unique = true, nullable = false)
    private Integer yearNumber;

    @Column(nullable = false, length = 20)
    private String label;
}
