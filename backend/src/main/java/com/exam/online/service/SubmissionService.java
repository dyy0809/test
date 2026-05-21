package com.exam.online.service;

import com.exam.online.dto.request.AnswerItem;
import com.exam.online.dto.request.SubmitExamRequest;
import com.exam.online.dto.response.GradeDetailItem;
import com.exam.online.dto.response.SubmissionSummary;
import com.exam.online.dto.response.SubmitResultResponse;
import com.exam.online.entity.*;
import com.exam.online.enums.SubmissionStatus;
import com.exam.online.exception.BusinessException;
import com.exam.online.exception.ResourceNotFoundException;
import com.exam.online.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 提交服务：编排答案提交、评分、结果查询的完整流程
 */
@Service
@RequiredArgsConstructor
public class SubmissionService {

    private final ExamRepository examRepository;
    private final ExamQuestionRepository examQuestionRepository;
    private final QuestionRepository questionRepository;
    private final ExamSubmissionRepository examSubmissionRepository;
    private final SubmissionAnswerRepository submissionAnswerRepository;
    private final GradingService gradingService;

    /** 重复提交检测时间窗口（秒） */
    private static final int DUPLICATE_WINDOW_SECONDS = 60;

    /**
     * 提交考试答案并自动评分
     * 整个流程在一个事务中完成，任何步骤失败则全部回滚
     */
    @Transactional
    public SubmitResultResponse submitExam(Long examId, SubmitExamRequest request) {
        // 1. 校验考试存在
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("考试不存在"));

        // 2. 校验重复提交（60秒窗口内同用户同考试）
        LocalDateTime windowStart = LocalDateTime.now().minusSeconds(DUPLICATE_WINDOW_SECONDS);
        boolean isDuplicate = examSubmissionRepository.existsByExamIdAndUserNameAndSubmitTimeAfter(
                examId, request.getUserName(), windowStart);
        if (isDuplicate) {
            throw new BusinessException(409, "请勿重复提交");
        }

        // 3. 获取该考试的所有题目（按排序）
        List<ExamQuestion> examQuestions = examQuestionRepository.findByExamIdOrderBySortOrderAsc(examId);
        List<Long> questionIds = examQuestions.stream()
                .map(ExamQuestion::getQuestionId)
                .collect(Collectors.toList());
        Set<Long> validQuestionIds = new HashSet<>(questionIds);

        // 4. 校验提交的 questionId 均属于该考试
        for (AnswerItem item : request.getAnswers()) {
            if (!validQuestionIds.contains(item.getQuestionId())) {
                throw new BusinessException(400, "题目不属于当前考试: " + item.getQuestionId());
            }
        }

        // 5. 查询题目详情
        List<Question> questions = questionRepository.findByIdIn(questionIds);
        Map<Long, Question> questionMap = questions.stream()
                .collect(Collectors.toMap(Question::getId, q -> q));

        // 按排序组装题目列表
        List<Question> orderedQuestions = examQuestions.stream()
                .map(eq -> questionMap.get(eq.getQuestionId()))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        // 6. 构建用户答案映射
        Map<Long, String> userAnswerMap = request.getAnswers().stream()
                .collect(Collectors.toMap(
                        AnswerItem::getQuestionId,
                        item -> item.getAnswer() != null ? item.getAnswer() : "",
                        (a, b) -> a  // 重复key取第一个
                ));

        // 7. 创建提交记录
        ExamSubmission submission = new ExamSubmission();
        submission.setExamId(examId);
        submission.setUserName(request.getUserName());
        submission.setSubmitTime(LocalDateTime.now());
        submission.setStatus(SubmissionStatus.SUBMITTED);
        submission = examSubmissionRepository.save(submission);

        // 8. 调用评分引擎
        List<GradeDetailItem> details = gradingService.gradeSubmission(orderedQuestions, userAnswerMap);
        int totalScore = gradingService.calculateTotalScore(details);

        // 9. 保存每题的答案明细
        final Long submissionId = submission.getId();
        List<SubmissionAnswer> answerRecords = details.stream()
                .map(detail -> {
                    SubmissionAnswer sa = new SubmissionAnswer();
                    sa.setSubmissionId(submissionId);
                    sa.setQuestionId(detail.getQuestionId());
                    sa.setUserAnswer(detail.getUserAnswer());
                    sa.setIsCorrect(detail.getIsCorrect());
                    sa.setEarnedScore(detail.getEarnedScore());
                    return sa;
                })
                .collect(Collectors.toList());
        submissionAnswerRepository.saveAll(answerRecords);

        // 10. 更新提交记录的总分和状态
        submission.setTotalScore(totalScore);
        submission.setStatus(SubmissionStatus.GRADED);
        examSubmissionRepository.save(submission);

        // 11. 组装响应
        return SubmitResultResponse.builder()
                .submissionId(submission.getId())
                .examTitle(exam.getTitle())
                .userName(request.getUserName())
                .totalScore(totalScore)
                .fullScore(exam.getTotalScore())
                .submitTime(submission.getSubmitTime())
                .details(details)
                .build();
    }

    /**
     * 查询某次考试的成绩详情
     */
    public SubmitResultResponse getResult(Long submissionId) {
        // 查询提交记录
        ExamSubmission submission = examSubmissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("提交记录不存在"));

        // 查询考试信息
        Exam exam = examRepository.findById(submission.getExamId())
                .orElseThrow(() -> new ResourceNotFoundException("考试不存在"));

        // 查询答案明细
        List<SubmissionAnswer> answers = submissionAnswerRepository.findBySubmissionId(submissionId);

        // 查询题目信息用于组装详情
        List<Long> questionIds = answers.stream()
                .map(SubmissionAnswer::getQuestionId)
                .collect(Collectors.toList());
        Map<Long, Question> questionMap = questionRepository.findByIdIn(questionIds).stream()
                .collect(Collectors.toMap(Question::getId, q -> q));

        // 组装每题详情
        List<GradeDetailItem> details = answers.stream()
                .map(sa -> {
                    Question q = questionMap.get(sa.getQuestionId());
                    return GradeDetailItem.builder()
                            .questionId(sa.getQuestionId())
                            .questionContent(q != null ? q.getContent() : "")
                            .questionType(q != null ? q.getType().name() : "")
                            .userAnswer(sa.getUserAnswer())
                            .correctAnswer(q != null ? q.getCorrectAnswer() : "")
                            .isCorrect(sa.getIsCorrect())
                            .earnedScore(sa.getEarnedScore())
                            .fullScore(q != null ? q.getScore() : 0)
                            .build();
                })
                .collect(Collectors.toList());

        return SubmitResultResponse.builder()
                .submissionId(submission.getId())
                .examTitle(exam.getTitle())
                .userName(submission.getUserName())
                .totalScore(submission.getTotalScore())
                .fullScore(exam.getTotalScore())
                .submitTime(submission.getSubmitTime())
                .details(details)
                .build();
    }

    /**
     * 按用户名查询所有考试记录
     */
    public List<SubmissionSummary> getHistory(String userName) {
        List<ExamSubmission> submissions = examSubmissionRepository
                .findByUserNameOrderBySubmitTimeDesc(userName);

        // 批量查询涉及的考试信息
        Set<Long> examIds = submissions.stream()
                .map(ExamSubmission::getExamId)
                .collect(Collectors.toSet());
        Map<Long, Exam> examMap = examRepository.findAllById(examIds).stream()
                .collect(Collectors.toMap(Exam::getId, e -> e));

        return submissions.stream()
                .map(sub -> {
                    Exam exam = examMap.get(sub.getExamId());
                    return SubmissionSummary.builder()
                            .submissionId(sub.getId())
                            .examId(sub.getExamId())
                            .examTitle(exam != null ? exam.getTitle() : "")
                            .userName(sub.getUserName())
                            .totalScore(sub.getTotalScore())
                            .fullScore(exam != null ? exam.getTotalScore() : 0)
                            .submitTime(sub.getSubmitTime())
                            .build();
                })
                .collect(Collectors.toList());
    }
}
