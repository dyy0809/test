package com.exam.online.repository;

import com.exam.online.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 题目数据访问接口
 */
@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

    /**
     * 根据ID列表批量查询题目
     */
    List<Question> findByIdIn(List<Long> ids);
}
