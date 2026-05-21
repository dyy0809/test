package com.exam.online.repository;

import com.exam.online.entity.ExamRandomConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 考试随机抽题配置数据访问接口
 */
@Repository
public interface ExamRandomConfigRepository extends JpaRepository<ExamRandomConfig, Long> {

    /**
     * 按考试ID查询所有题型配额配置
     */
    List<ExamRandomConfig> findByExamId(Long examId);
}
