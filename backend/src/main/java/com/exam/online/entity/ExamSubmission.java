package com.exam.online.entity;

import com.exam.online.enums.SubmissionStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 考试提交记录实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "exam_submission")
public class ExamSubmission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 关联的考试ID */
    @Column(name = "exam_id", nullable = false)
    private Long examId;

    /** 关联的考试会话ID（随机抽题模式下使用） */
    @Column(name = "attempt_id")
    private Long attemptId;

    /** 关联的用户ID（预留，当前可为空） */
    @Column(name = "user_id")
    private Long userId;

    /** 考生姓名/标识 */
    @Column(name = "user_name", nullable = false, length = 100)
    private String userName;

    /** 提交时间 */
    @Column(name = "submit_time", nullable = false)
    private LocalDateTime submitTime;

    /** 得分（评分后填入） */
    @Column(name = "total_score")
    private Integer totalScore;

    /** 状态：SUBMITTED/GRADED */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SubmissionStatus status;
}
