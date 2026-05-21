package com.exam.online.service;

import com.exam.online.dto.response.ExamDetailResponse;
import com.exam.online.dto.response.ExamListResponse;
import com.exam.online.dto.response.QuestionResponse;
import com.exam.online.entity.Exam;
import com.exam.online.entity.ExamQuestion;
import com.exam.online.entity.Question;
import com.exam.online.exception.ResourceNotFoundException;
import com.exam.online.repository.ExamQuestionRepository;
import com.exam.online.repository.ExamRepository;
import com.exam.online.repository.QuestionRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 考试服务：提供考试列表、详情、题目查询功能
 */
@Service
@RequiredArgsConstructor
public class ExamService {

    private final ExamRepository examRepository;
    private final ExamQuestionRepository examQuestionRepository;
    private final QuestionRepository questionRepository;
    private final ObjectMapper objectMapper;

    /**
     * 获取所有考试列表
     */
    public List<ExamListResponse> listExams() {
        return examRepository.findAll().stream()
                .map(exam -> ExamListResponse.builder()
                        .id(exam.getId())
                        .title(exam.getTitle())
                        .description(exam.getDescription())
                        .durationMinutes(exam.getDurationMinutes())
                        .totalScore(exam.getTotalScore())
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * 获取考试详情（包含题目数量）
     */
    public ExamDetailResponse getExamDetail(Long examId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("考试不存在"));

        // 查询该考试关联的题目数量
        List<ExamQuestion> examQuestions = examQuestionRepository.findByExamIdOrderBySortOrderAsc(examId);

        return ExamDetailResponse.builder()
                .id(exam.getId())
                .title(exam.getTitle())
                .description(exam.getDescription())
                .durationMinutes(exam.getDurationMinutes())
                .totalScore(exam.getTotalScore())
                .questionCount(examQuestions.size())
                .build();
    }

    /**
     * 获取考试的所有题目（不含正确答案）
     */
    public List<QuestionResponse> getQuestions(Long examId) {
        // 验证考试存在
        if (!examRepository.existsById(examId)) {
            throw new ResourceNotFoundException("考试不存在");
        }

        // 按排序获取题目ID列表
        List<ExamQuestion> examQuestions = examQuestionRepository.findByExamIdOrderBySortOrderAsc(examId);
        List<Long> questionIds = examQuestions.stream()
                .map(ExamQuestion::getQuestionId)
                .collect(Collectors.toList());

        // 批量查询题目
        List<Question> questions = questionRepository.findByIdIn(questionIds);

        // 构建ID到题目的映射，保持排序
        Map<Long, Question> questionMap = questions.stream()
                .collect(Collectors.toMap(Question::getId, q -> q));

        // 按排序顺序组装响应（不含正确答案）
        return examQuestions.stream()
                .map(eq -> questionMap.get(eq.getQuestionId()))
                .filter(q -> q != null)
                .map(this::toQuestionResponse)
                .collect(Collectors.toList());
    }

    /**
     * 将 Question 实体转换为 QuestionResponse（解析 options JSON，不含正确答案）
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
