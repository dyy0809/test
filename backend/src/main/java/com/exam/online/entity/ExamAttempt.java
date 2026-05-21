package com.exam.online.entity;

import com.exam.online.enums.AttemptStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 考试作答会话实体（记录每个用户的随机抽题结果）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "exam_attempt")
public class ExamAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 关联的考试ID */
    @Column(name = "exam_id", nullable = false)
    private Long examId;

    /** 考生姓名 */
    @Column(name = "user_name", nullable = false, length = 100)
    private String userName;

    /** 开始时间 */
    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    /** 会话状态 */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AttemptStatus status;
}
