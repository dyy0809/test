package com.exam.online.controller;

import com.exam.online.dto.request.StartAttemptRequest;
import com.exam.online.dto.request.SubmitExamRequest;
import com.exam.online.dto.response.QuestionResponse;
import com.exam.online.dto.response.StartAttemptResponse;
import com.exam.online.dto.response.SubmitResultResponse;
import com.exam.online.service.ExamAttemptService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 考试会话相关接口（随机抽题模式）
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ExamAttemptController {

    private final ExamAttemptService examAttemptService;

    /**
     * 开始考试会话（触发随机抽题）
     * 若用户已有未完成会话，返回已有会话信息（断点续答）
     */
    @PostMapping("/exams/{examId}/attempts")
    public StartAttemptResponse startAttempt(
            @PathVariable Long examId,
            @Valid @RequestBody StartAttemptRequest request) {
        return examAttemptService.startAttempt(examId, request);
    }

    /**
     * 获取会话中的题目列表（用户抽到的随机题目）
     */
    @GetMapping("/attempts/{attemptId}/questions")
    public List<QuestionResponse> getAttemptQuestions(@PathVariable Long attemptId) {
        return examAttemptService.getAttemptQuestions(attemptId);
    }

    /**
     * 提交会话答案并自动评分
     */
    @PostMapping("/attempts/{attemptId}/submit")
    public SubmitResultResponse submitAttempt(
            @PathVariable Long attemptId,
            @Valid @RequestBody SubmitExamRequest request) {
        return examAttemptService.submitAttempt(attemptId, request);
    }
}
