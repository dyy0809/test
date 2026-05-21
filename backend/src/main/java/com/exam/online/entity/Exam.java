package com.exam.online.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 考试实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "exam")
public class Exam {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 考试名称 */
    @Column(nullable = false, length = 200)
    private String title;

    /** 考试描述 */
    @Column(length = 500)
    private String description;

    /** 考试时长（分钟） */
    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    /** 总分 */
    @Column(name = "total_score", nullable = false)
    private Integer totalScore;
}
