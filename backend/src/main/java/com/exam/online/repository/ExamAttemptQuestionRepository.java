package com.exam.online.repository;

import com.exam.online.entity.ExamAttemptQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 考试会话-题目关联数据访问接口
 */
@Repository
public interface ExamAttemptQuestionRepository extends JpaRepository<ExamAttemptQuestion, Long> {

    /**
     * 按会话ID查询所有抽到的题目，按排序顺序返回
     */
    List<ExamAttemptQuestion> findByAttemptIdOrderBySortOrderAsc(Long attemptId);
}
