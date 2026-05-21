package com.exam.online.entity;

import com.exam.online.enums.QuestionType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 题目实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "question")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 题目内容（填空题用____标记填空位置） */
    @Column(nullable = false, length = 1000)
    private String content;

    /** 题目类型 */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private QuestionType type;

    /** 选项列表，JSON数组格式存储；填空题为null */
    @Column(length = 2000)
    private String options;

    /** 正确答案 */
    @Column(name = "correct_answer", nullable = false, length = 200)
    private String correctAnswer;

    /** 该题分值 */
    @Column(nullable = false)
    private Integer score;
}
