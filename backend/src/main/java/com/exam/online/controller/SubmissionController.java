package com.exam.online.controller;

import com.exam.online.dto.request.SubmitExamRequest;
import com.exam.online.dto.response.SubmissionSummary;
import com.exam.online.dto.response.SubmitResultResponse;
import com.exam.online.service.SubmissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 提交与成绩相关接口
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SubmissionController {

    private final SubmissionService submissionService;

    /**
     * 提交考试答案并自动评分
     */
    @PostMapping("/exams/{examId}/submit")
    public SubmitResultResponse submitExam(
            @PathVariable Long examId,
            @Valid @RequestBody SubmitExamRequest request) {
        return submissionService.submitExam(examId, request);
    }

    /**
     * 查询某次考试的成绩详情
     */
    @GetMapping("/submissions/{submissionId}")
    public SubmitResultResponse getResult(@PathVariable Long submissionId) {
        return submissionService.getResult(submissionId);
    }

    /**
     * 按用户名查询所有考试记录
     */
    @GetMapping("/submissions")
    public List<SubmissionSummary> getHistory(@RequestParam String userName) {
        return submissionService.getHistory(userName);
    }
}
