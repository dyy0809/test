package com.exam.online.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 提交答案明细实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "submission_answer")
public class SubmissionAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 关联的提交记录ID */
    @Column(name = "submission_id", nullable = false)
    private Long submissionId;

    /** 关联的题目ID */
    @Column(name = "question_id", nullable = false)
    private Long questionId;

    /** 用户作答内容 */
    @Column(name = "user_answer", length = 500)
    private String userAnswer;

    /** 是否正确（评分后填入） */
    @Column(name = "is_correct")
    private Boolean isCorrect;

    /** 得分（评分后填入） */
    @Column(name = "earned_score")
    private Integer earnedScore;
}
