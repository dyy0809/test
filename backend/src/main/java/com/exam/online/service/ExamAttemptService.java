package com.exam.online.service;

import com.exam.online.dto.request.StartAttemptRequest;
import com.exam.online.dto.request.SubmitExamRequest;
import com.exam.online.dto.request.AnswerItem;
import com.exam.online.dto.response.*;
import com.exam.online.entity.*;
import com.exam.online.enums.AttemptStatus;
import com.exam.online.enums.QuestionType;
import com.exam.online.enums.SubmissionStatus;
import com.exam.online.exception.BusinessException;
import com.exam.online.exception.ResourceNotFoundException;
import com.exam.online.repository.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 考试会话服务：管理随机抽题、会话生命周期、答题提交
 */
@Service
@RequiredArgsConstructor
public class ExamAttemptService {

    private final ExamRepository examRepository;
    private final ExamQuestionRepository examQuestionRepository;
    private final QuestionRepository questionRepository;
    private final ExamRandomConfigRepository examRandomConfigRepository;
    private final ExamAttemptRepository examAttemptRepository;
    private final ExamAttemptQuestionRepository examAttemptQuestionRepository;
    private final ExamSubmissionRepository examSubmissionRepository;
    private final SubmissionAnswerRepository submissionAnswerRepository;
    private final GradingService gradingService;
    private final ObjectMapper objectMapper;

    /**
     * 开始考试会话：随机抽取题目并绑定到用户
     * 若用户已有进行中的会话，直接返回该会话（支持断点续答）
     */
    @Transactional
    public StartAttemptResponse startAttempt(Long examId, StartAttemptRequest request) {
        // 1. 验证考试存在
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("考试不存在"));

        String userName = request.getUserName().trim();

        // 2. 检查是否有未完成的会话（断点续答）
        Optional<ExamAttempt> existingAttempt = examAttemptRepository
                .findByExamIdAndUserNameAndStatus(examId, userName, AttemptStatus.IN_PROGRESS);
        if (existingAttempt.isPresent()) {
            ExamAttempt attempt = existingAttempt.get();
            int questionCount = examAttemptQuestionRepository
                    .findByAttemptIdOrderBySortOrderAsc(attempt.getId()).size();
            return buildStartAttemptResponse(attempt, exam, questionCount);
        }

        // 3. 加载抽题配置
        List<ExamRandomConfig> configs = examRandomConfigRepository.findByExamId(examId);
        if (configs.isEmpty()) {
            throw new BusinessException(400, "该考试未配置随机抽题规则");
        }

        // 4. 从题库池加载所有题目ID
        List<ExamQuestion> poolAssociations = examQuestionRepository.findByExamIdOrderBySortOrderAsc(examId);
        List<Long> poolQuestionIds = poolAssociations.stream()
                .map(ExamQuestion::getQuestionId)
                .collect(Collectors.toList());

        // 5. 批量查询题目详情
        List<Question> poolQuestions = questionRepository.findByIdIn(poolQuestionIds);

        // 6. 按题型分组
        Map<QuestionType, List<Question>> questionsByType = poolQuestions.stream()
                .collect(Collectors.groupingBy(Question::getType));

        // 7. 按配额随机抽取
        List<Question> selectedQuestions = new ArrayList<>();
        int totalScore = 0;

        for (ExamRandomConfig config : configs) {
            List<Question> typePool = questionsByType.getOrDefault(config.getQuestionType(), Collections.emptyList());

            if (typePool.size() < config.getDrawCount()) {
                throw new BusinessException(400,
                        "题库中 " + config.getQuestionType().name() + " 类型题目不足，需要 "
                                + config.getDrawCount() + " 道，实际 " + typePool.size() + " 道");
            }

            // 打乱顺序后取前N个
            List<Question> shuffled = new ArrayList<>(typePool);
            Collections.shuffle(shuffled);
            selectedQuestions.addAll(shuffled.subList(0, config.getDrawCount()));
            totalScore += config.getDrawCount() * config.getScorePerQuestion();
        }

        // 8. 创建会话记录
        ExamAttempt attempt = new ExamAttempt();
        attempt.setExamId(examId);
        attempt.setUserName(userName);
        attempt.setStartTime(LocalDateTime.now());
        attempt.setStatus(AttemptStatus.IN_PROGRESS);
        attempt = examAttemptRepository.save(attempt);

        // 9. 保存会话题目关联（分配排序号）
        final Long attemptId = attempt.getId();
        List<ExamAttemptQuestion> attemptQuestions = new ArrayList<>();
        for (int i = 0; i < selectedQuestions.size(); i++) {
            ExamAttemptQuestion aq = new ExamAttemptQuestion();
            aq.setAttemptId(attemptId);
            aq.setQuestionId(selectedQuestions.get(i).getId());
            aq.setSortOrder(i + 1);
            attemptQuestions.add(aq);
        }
        examAttemptQuestionRepository.saveAll(attemptQuestions);

        return buildStartAttemptResponse(attempt, exam, selectedQuestions.size());
    }

    /**
     * 获取会话中的题目列表（不含正确答案）
     */
    public List<QuestionResponse> getAttemptQuestions(Long attemptId) {
        // 验证会话存在
        ExamAttempt attempt = examAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("考试会话不存在"));

        // 获取该会话的题目关联
        List<ExamAttemptQuestion> attemptQuestions = examAttemptQuestionRepository
                .findByAttemptIdOrderBySortOrderAsc(attemptId);

        List<Long> questionIds = attemptQuestions.stream()
                .map(ExamAttemptQuestion::getQuestionId)
                .collect(Collectors.toList());

        // 批量查询题目
        List<Question> questions = questionRepository.findByIdIn(questionIds);
        Map<Long, Question> questionMap = questions.stream()
                .collect(Collectors.toMap(Question::getId, q -> q));

        // 按排序组装响应（不含正确答案）
        return attemptQuestions.stream()
                .map(aq -> questionMap.get(aq.getQuestionId()))
                .filter(Objects::nonNull)
                .map(this::toQuestionResponse)
                .collect(Collectors.toList());
    }

    /**
     * 提交会话的答案并自动评分
     */
    @Transactional
    public SubmitResultResponse submitAttempt(Long attemptId, SubmitExamRequest request) {
        // 1. 验证会话存在且状态为进行中
        ExamAttempt attempt = examAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("考试会话不存在"));

        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            throw new BusinessException(409, "该考试已提交，不能重复提交");
        }

        // 2. 验证用户名匹配
        if (!attempt.getUserName().equals(request.getUserName().trim())) {
            throw new BusinessException(403, "无权提交此考试会话");
        }

        // 3. 获取该会话的有效题目集合
        List<ExamAttemptQuestion> attemptQuestions = examAttemptQuestionRepository
                .findByAttemptIdOrderBySortOrderAsc(attemptId);
        List<Long> questionIds = attemptQuestions.stream()
                .map(ExamAttemptQuestion::getQuestionId)
                .collect(Collectors.toList());
        Set<Long> validQuestionIds = new HashSet<>(questionIds);

        // 4. 验证提交的答案中 questionId 均属于该会话
        for (AnswerItem item : request.getAnswers()) {
            if (!validQuestionIds.contains(item.getQuestionId())) {
                throw new BusinessException(400, "题目不属于当前考试会话: " + item.getQuestionId());
            }
        }

        // 5. 查询题目详情
        List<Question> questions = questionRepository.findByIdIn(questionIds);
        Map<Long, Question> questionMap = questions.stream()
                .collect(Collectors.toMap(Question::getId, q -> q));

        // 按排序组装题目列表
        List<Question> orderedQuestions = attemptQuestions.stream()
                .map(aq -> questionMap.get(aq.getQuestionId()))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        // 6. 构建用户答案映射
        Map<Long, String> userAnswerMap = request.getAnswers().stream()
                .collect(Collectors.toMap(
                        AnswerItem::getQuestionId,
                        item -> item.getAnswer() != null ? item.getAnswer() : "",
                        (a, b) -> a
                ));

        // 7. 获取考试信息
        Exam exam = examRepository.findById(attempt.getExamId())
                .orElseThrow(() -> new ResourceNotFoundException("考试不存在"));

        // 8. 创建提交记录
        ExamSubmission submission = new ExamSubmission();
        submission.setExamId(attempt.getExamId());
        submission.setAttemptId(attemptId);
        submission.setUserName(request.getUserName().trim());
        submission.setSubmitTime(LocalDateTime.now());
        submission.setStatus(SubmissionStatus.SUBMITTED);
        submission = examSubmissionRepository.save(submission);

        // 9. 调用评分引擎
        List<GradeDetailItem> details = gradingService.gradeSubmission(orderedQuestions, userAnswerMap);
        int totalScore = gradingService.calculateTotalScore(details);

        // 10. 保存答案明细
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

        // 11. 更新提交记录的总分和状态
        submission.setTotalScore(totalScore);
        submission.setStatus(SubmissionStatus.GRADED);
        examSubmissionRepository.save(submission);

        // 12. 将会话标记为已提交
        attempt.setStatus(AttemptStatus.SUBMITTED);
        examAttemptRepository.save(attempt);

        // 13. 计算试卷满分
        int fullScore = exam.getTotalScore();

        // 14. 组装响应
        return SubmitResultResponse.builder()
                .submissionId(submission.getId())
                .examTitle(exam.getTitle())
                .userName(request.getUserName().trim())
                .totalScore(totalScore)
                .fullScore(fullScore)
                .submitTime(submission.getSubmitTime())
                .details(details)
                .build();
    }

    /**
     * 构建开始会话响应
     */
    private StartAttemptResponse buildStartAttemptResponse(ExamAttempt attempt, Exam exam, int questionCount) {
        // 计算总分（从配置中累加）
        List<ExamRandomConfig> configs = examRandomConfigRepository.findByExamId(exam.getId());
        int totalScore = configs.stream()
                .mapToInt(c -> c.getDrawCount() * c.getScorePerQuestion())
                .sum();

        return StartAttemptResponse.builder()
                .attemptId(attempt.getId())
                .examTitle(exam.getTitle())
                .questionCount(questionCount)
                .durationMinutes(exam.getDurationMinutes())
                .totalScore(totalScore)
                .build();
    }

    /**
     * 将 Question 实体转换为 QuestionResponse（不含正确答案）
     */
    private QuestionResponse toQuestionResponse(Question question) {
        List<String> optionList = parseOptions(question.getOptions());
        return QuestionResponse.builder()
                .id(question.getId())
                .content(question.getContent())
                .type(question.getType().name())
                .options(optionList)
                .score(question.getScore())
                .build();
    }

    /**
     * 解析 JSON 格式的选项字符串为列表
     */
    private List<String> parseOptions(String optionsJson) {
        if (optionsJson == null || optionsJson.isBlank()) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(optionsJson, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
