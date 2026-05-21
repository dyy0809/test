package com.exam.online.repository;

import com.exam.online.entity.Exam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * 考试数据访问接口
 */
@Repository
public interface ExamRepository extends JpaRepository<Exam, Long> {
}
