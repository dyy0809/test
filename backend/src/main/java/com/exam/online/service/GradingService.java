package com.exam.online.service;

import com.exam.online.dto.response.GradeDetailItem;
import com.exam.online.entity.Question;
import com.exam.online.enums.QuestionType;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 评分服务：根据题目类型自动评分
 *
 * 评分规则：
 * - 单选题：精确匹配得满分，否则0分
 * - 多选题：完全一致（忽略顺序）得满分，少选或多选均0分
 * - 判断题：精确匹配得满分，否则0分
 * - 填空题：去首尾空格、忽略大小写匹配得满分，否则0分
 */
@Service
public class GradingService {

    /**
     * 对一次考试提交进行评分
     *
     * @param questions     考试中的所有题目（按排序）
     * @param userAnswerMap 用户答案映射：questionId → userAnswer
     * @return 评分详情列表
     */
    public List<GradeDetailItem> gradeSubmission(List<Question> questions, Map<Long, String> userAnswerMap) {
        List<GradeDetailItem> details = new ArrayList<>();

        for (Question question : questions) {
            String userAnswer = userAnswerMap.get(question.getId());
            GradeDetailItem detail = gradeQuestion(question, userAnswer);
            details.add(detail);
        }

        return details;
    }

    /**
     * 计算评分结果的总分
     */
    public int calculateTotalScore(List<GradeDetailItem> details) {
        return details.stream()
                .mapToInt(GradeDetailItem::getEarnedScore)
                .sum();
    }

    /**
     * 对单道题评分
     */
    private GradeDetailItem gradeQuestion(Question question, String userAnswer) {
        boolean correct = false;
        int earnedScore = 0;

        // 用户未作答或答案为空，直接判0分
        if (userAnswer != null && !userAnswer.isBlank()) {
            correct = switch (question.getType()) {
                case SINGLE_CHOICE -> gradeSingleChoice(question.getCorrectAnswer(), userAnswer);
                case MULTIPLE_CHOICE -> gradeMultipleChoice(question.getCorrectAnswer(), userAnswer);
                case TRUE_FALSE -> gradeTrueFalse(question.getCorrectAnswer(), userAnswer);
                case FILL_IN_BLANK -> gradeFillInBlank(question.getCorrectAnswer(), userAnswer);
            };
        }

        if (correct) {
            earnedScore = question.getScore();
        }

        return GradeDetailItem.builder()
                .questionId(question.getId())
                .questionContent(question.getContent())
                .questionType(question.getType().name())
                .userAnswer(userAnswer)
                .correctAnswer(question.getCorrectAnswer())
                .isCorrect(correct)
                .earnedScore(earnedScore)
                .fullScore(question.getScore())
                .build();
    }

    /**
     * 单选题评分：trim + 大写后精确匹配
     */
    private boolean gradeSingleChoice(String correctAnswer, String userAnswer) {
        return correctAnswer.trim().toUpperCase()
                .equals(userAnswer.trim().toUpperCase());
    }

    /**
     * 多选题评分：按逗号分割 → trim → 大写 → 去重 → 排序后比较集合是否完全一致
     * 少选或多选均为0分
     */
    private boolean gradeMultipleChoice(String correctAnswer, String userAnswer) {
        Set<String> correctSet = parseMultipleAnswer(correctAnswer);
        Set<String> userSet = parseMultipleAnswer(userAnswer);
        return correctSet.equals(userSet);
    }

    /**
     * 解析多选答案字符串为排序去重的集合
     */
    private Set<String> parseMultipleAnswer(String answer) {
        if (answer == null || answer.isBlank()) {
            return Collections.emptySet();
        }
        return Arrays.stream(answer.split(","))
                .map(String::trim)
                .map(String::toUpperCase)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toCollection(TreeSet::new));
    }

    /**
     * 判断题评分：trim + 大写后精确匹配
     */
    private boolean gradeTrueFalse(String correctAnswer, String userAnswer) {
        return correctAnswer.trim().toUpperCase()
                .equals(userAnswer.trim().toUpperCase());
    }

    /**
     * 填空题评分：去首尾空格后忽略大小写比较
     */
    private boolean gradeFillInBlank(String correctAnswer, String userAnswer) {
        return correctAnswer.trim().equalsIgnoreCase(userAnswer.trim());
    }
}
