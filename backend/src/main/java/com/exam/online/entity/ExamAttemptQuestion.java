package com.exam.online.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 考试会话-题目关联实体（记录该用户本次考试抽到的具体题目）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "exam_attempt_question")
public class ExamAttemptQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 关联的会话ID */
    @Column(name = "attempt_id", nullable = false)
    private Long attemptId;

    /** 关联的题目ID */
    @Column(name = "question_id", nullable = false)
    private Long questionId;

    /** 题目在本次考试中的排序 */
    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;
}
