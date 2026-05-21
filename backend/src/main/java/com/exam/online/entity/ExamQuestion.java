package com.exam.online.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 考试-题目关联实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "exam_question")
public class ExamQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 关联的考试ID */
    @Column(name = "exam_id", nullable = false)
    private Long examId;

    /** 关联的题目ID */
    @Column(name = "question_id", nullable = false)
    private Long questionId;

    /** 题目在考试中的排序（从1开始） */
    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;
}
