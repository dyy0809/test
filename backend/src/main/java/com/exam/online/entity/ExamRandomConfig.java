package com.exam.online.entity;

import com.exam.online.enums.QuestionType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 考试随机抽题配置实体（按题型配额）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "exam_random_config")
public class ExamRandomConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 关联的考试ID */
    @Column(name = "exam_id", nullable = false)
    private Long examId;

    /** 题目类型 */
    @Enumerated(EnumType.STRING)
    @Column(name = "question_type", nullable = false, length = 20)
    private QuestionType questionType;

    /** 该类型抽取数量 */
    @Column(name = "draw_count", nullable = false)
    private Integer drawCount;

    /** 该类型每题分值 */
    @Column(name = "score_per_question", nullable = false)
    private Integer scorePerQuestion;
}
