package com.exam.online.repository;

import com.exam.online.entity.ExamQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 考试-题目关联数据访问接口
 */
@Repository
public interface ExamQuestionRepository extends JpaRepository<ExamQuestion, Long> {

    /**
     * 按考试ID查询关联题目，按排序字段升序
     */
    List<ExamQuestion> findByExamIdOrderBySortOrderAsc(Long examId);
}
