package com.exam.online.repository;

import com.exam.online.entity.SubmissionAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 提交答案明细数据访问接口
 */
@Repository
public interface SubmissionAnswerRepository extends JpaRepository<SubmissionAnswer, Long> {

    /**
     * 根据提交记录ID查询所有答案明细
     */
    List<SubmissionAnswer> findBySubmissionId(Long submissionId);
}
