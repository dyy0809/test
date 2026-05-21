package com.exam.online.repository;

import com.exam.online.entity.ExamAttempt;
import com.exam.online.enums.AttemptStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 考试会话数据访问接口
 */
@Repository
public interface ExamAttemptRepository extends JpaRepository<ExamAttempt, Long> {

    /**
     * 查找某用户在某考试下的指定状态的会话（用于断点续答检测）
     */
    Optional<ExamAttempt> findByExamIdAndUserNameAndStatus(Long examId, String userName, AttemptStatus status);
}
