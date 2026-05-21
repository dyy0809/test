package com.exam.online.controller;

import com.exam.online.dto.response.ExamDetailResponse;
import com.exam.online.dto.response.ExamListResponse;
import com.exam.online.dto.response.QuestionResponse;
import com.exam.online.service.ExamService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 考试相关接口
 */
@RestController
@RequestMapping("/api/exams")
@RequiredArgsConstructor
public class ExamController {

    private final ExamService examService;

    /**
     * 获取考试列表
     */
    @GetMapping
    public List<ExamListResponse> listExams() {
        return examService.listExams();
    }

    /**
     * 获取考试详情
     */
    @GetMapping("/{examId}")
    public ExamDetailResponse getExamDetail(@PathVariable Long examId) {
        return examService.getExamDetail(examId);
    }

    /**
     * 获取考试的所有题目（不含正确答案）
     */
    @GetMapping("/{examId}/questions")
    public List<QuestionResponse> getQuestions(@PathVariable Long examId) {
        return examService.getQuestions(examId);
    }
}
