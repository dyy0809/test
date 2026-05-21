package com.exam.online.repository;

import com.exam.online.entity.ExamSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 考试提交记录数据访问接口
 */
@Repository
public interface ExamSubmissionRepository extends JpaRepository<ExamSubmission, Long> {

    /**
     * 按用户名查询所有提交记录，按提交时间倒序
     */
    List<ExamSubmission> findByUserNameOrderBySubmitTimeDesc(String userName);

    /**
     * 检测重复提交：同一用户、同一考试、指定时间之后是否有提交记录
     */
    boolean existsByExamIdAndUserNameAndSubmitTimeAfter(Long examId, String userName, LocalDateTime afterTime);
}
