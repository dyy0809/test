package com.exam.online.service;

import com.exam.online.dto.response.GradeDetailItem;
import com.exam.online.entity.Question;
import com.exam.online.enums.QuestionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * GradingService 单元测试
 * 覆盖所有题型的评分逻辑和边界场景
 */
class GradingServiceTest {

    private GradingService gradingService;

    @BeforeEach
    void setUp() {
        gradingService = new GradingService();
    }

    // ============ 单选题测试 ============

    @Test
    @DisplayName("单选题 - 答对得满分")
    void singleChoice_correct() {
        Question q = buildQuestion(1L, QuestionType.SINGLE_CHOICE, "B", 5);
        Map<Long, String> answers = Map.of(1L, "B");

        List<GradeDetailItem> result = gradingService.gradeSubmission(List.of(q), answers);

        assertEquals(1, result.size());
        assertTrue(result.get(0).getIsCorrect());
        assertEquals(5, result.get(0).getEarnedScore());
    }

    @Test
    @DisplayName("单选题 - 答错得0分")
    void singleChoice_wrong() {
        Question q = buildQuestion(1L, QuestionType.SINGLE_CHOICE, "B", 5);
        Map<Long, String> answers = Map.of(1L, "A");

        List<GradeDetailItem> result = gradingService.gradeSubmission(List.of(q), answers);

        assertFalse(result.get(0).getIsCorrect());
        assertEquals(0, result.get(0).getEarnedScore());
    }

    @Test
    @DisplayName("单选题 - 大小写不敏感")
    void singleChoice_caseInsensitive() {
        Question q = buildQuestion(1L, QuestionType.SINGLE_CHOICE, "B", 5);
        Map<Long, String> answers = Map.of(1L, "b");

        List<GradeDetailItem> result = gradingService.gradeSubmission(List.of(q), answers);

        assertTrue(result.get(0).getIsCorrect());
        assertEquals(5, result.get(0).getEarnedScore());
    }

    // ============ 多选题测试 ============

    @Test
    @DisplayName("多选题 - 完全正确得满分")
    void multipleChoice_correct() {
        Question q = buildQuestion(2L, QuestionType.MULTIPLE_CHOICE, "A,B,C", 10);
        Map<Long, String> answers = Map.of(2L, "A,B,C");

        List<GradeDetailItem> result = gradingService.gradeSubmission(List.of(q), answers);

        assertTrue(result.get(0).getIsCorrect());
        assertEquals(10, result.get(0).getEarnedScore());
    }

    @Test
    @DisplayName("多选题 - 顺序不同仍然正确")
    void multipleChoice_differentOrder() {
        Question q = buildQuestion(2L, QuestionType.MULTIPLE_CHOICE, "A,B,C", 10);
        Map<Long, String> answers = Map.of(2L, "C,A,B");

        List<GradeDetailItem> result = gradingService.gradeSubmission(List.of(q), answers);

        assertTrue(result.get(0).getIsCorrect());
        assertEquals(10, result.get(0).getEarnedScore());
    }

    @Test
    @DisplayName("多选题 - 少选得0分")
    void multipleChoice_missingOption() {
        Question q = buildQuestion(2L, QuestionType.MULTIPLE_CHOICE, "A,B,C", 10);
        Map<Long, String> answers = Map.of(2L, "A,B");

        List<GradeDetailItem> result = gradingService.gradeSubmission(List.of(q), answers);

        assertFalse(result.get(0).getIsCorrect());
        assertEquals(0, result.get(0).getEarnedScore());
    }

    @Test
    @DisplayName("多选题 - 多选得0分")
    void multipleChoice_extraOption() {
        Question q = buildQuestion(2L, QuestionType.MULTIPLE_CHOICE, "A,B,C", 10);
        Map<Long, String> answers = Map.of(2L, "A,B,C,D");

        List<GradeDetailItem> result = gradingService.gradeSubmission(List.of(q), answers);

        assertFalse(result.get(0).getIsCorrect());
        assertEquals(0, result.get(0).getEarnedScore());
    }

    @Test
    @DisplayName("多选题 - 重复字母去重后正确")
    void multipleChoice_duplicateLetters() {
        Question q = buildQuestion(2L, QuestionType.MULTIPLE_CHOICE, "A,B,C", 10);
        Map<Long, String> answers = Map.of(2L, "A,A,B,C");

        List<GradeDetailItem> result = gradingService.gradeSubmission(List.of(q), answers);

        assertTrue(result.get(0).getIsCorrect());
        assertEquals(10, result.get(0).getEarnedScore());
    }

    // ============ 判断题测试 ============

    @Test
    @DisplayName("判断题 - 答对得满分")
    void trueFalse_correct() {
        Question q = buildQuestion(3L, QuestionType.TRUE_FALSE, "TRUE", 5);
        Map<Long, String> answers = Map.of(3L, "TRUE");

        List<GradeDetailItem> result = gradingService.gradeSubmission(List.of(q), answers);

        assertTrue(result.get(0).getIsCorrect());
        assertEquals(5, result.get(0).getEarnedScore());
    }

    @Test
    @DisplayName("判断题 - 答错得0分")
    void trueFalse_wrong() {
        Question q = buildQuestion(3L, QuestionType.TRUE_FALSE, "TRUE", 5);
        Map<Long, String> answers = Map.of(3L, "FALSE");

        List<GradeDetailItem> result = gradingService.gradeSubmission(List.of(q), answers);

        assertFalse(result.get(0).getIsCorrect());
        assertEquals(0, result.get(0).getEarnedScore());
    }

    // ============ 填空题测试 ============

    @Test
    @DisplayName("填空题 - 精确匹配得满分")
    void fillInBlank_correct() {
        Question q = buildQuestion(4L, QuestionType.FILL_IN_BLANK, "Object", 10);
        Map<Long, String> answers = Map.of(4L, "Object");

        List<GradeDetailItem> result = gradingService.gradeSubmission(List.of(q), answers);

        assertTrue(result.get(0).getIsCorrect());
        assertEquals(10, result.get(0).getEarnedScore());
    }

    @Test
    @DisplayName("填空题 - 大小写不同仍正确")
    void fillInBlank_caseInsensitive() {
        Question q = buildQuestion(4L, QuestionType.FILL_IN_BLANK, "Object", 10);
        Map<Long, String> answers = Map.of(4L, "OBJECT");

        List<GradeDetailItem> result = gradingService.gradeSubmission(List.of(q), answers);

        assertTrue(result.get(0).getIsCorrect());
        assertEquals(10, result.get(0).getEarnedScore());
    }

    @Test
    @DisplayName("填空题 - 首尾空格trim后正确")
    void fillInBlank_trimWhitespace() {
        Question q = buildQuestion(4L, QuestionType.FILL_IN_BLANK, "Object", 10);
        Map<Long, String> answers = Map.of(4L, "  Object  ");

        List<GradeDetailItem> result = gradingService.gradeSubmission(List.of(q), answers);

        assertTrue(result.get(0).getIsCorrect());
        assertEquals(10, result.get(0).getEarnedScore());
    }

    @Test
    @DisplayName("填空题 - 答案错误得0分")
    void fillInBlank_wrong() {
        Question q = buildQuestion(4L, QuestionType.FILL_IN_BLANK, "Object", 10);
        Map<Long, String> answers = Map.of(4L, "String");

        List<GradeDetailItem> result = gradingService.gradeSubmission(List.of(q), answers);

        assertFalse(result.get(0).getIsCorrect());
        assertEquals(0, result.get(0).getEarnedScore());
    }

    // ============ 边界场景测试 ============

    @Test
    @DisplayName("未作答的题目得0分")
    void unansweredQuestion_zeroScore() {
        Question q = buildQuestion(1L, QuestionType.SINGLE_CHOICE, "B", 5);
        Map<Long, String> answers = new HashMap<>(); // 空答案

        List<GradeDetailItem> result = gradingService.gradeSubmission(List.of(q), answers);

        assertFalse(result.get(0).getIsCorrect());
        assertEquals(0, result.get(0).getEarnedScore());
    }

    @Test
    @DisplayName("全部答对得100分")
    void allCorrect_fullScore() {
        List<Question> questions = List.of(
                buildQuestion(1L, QuestionType.SINGLE_CHOICE, "B", 5),
                buildQuestion(2L, QuestionType.MULTIPLE_CHOICE, "A,B,C", 10),
                buildQuestion(3L, QuestionType.TRUE_FALSE, "TRUE", 5),
                buildQuestion(4L, QuestionType.FILL_IN_BLANK, "Object", 10)
        );
        Map<Long, String> answers = Map.of(
                1L, "B",
                2L, "A,B,C",
                3L, "TRUE",
                4L, "Object"
        );

        List<GradeDetailItem> result = gradingService.gradeSubmission(questions, answers);
        int total = gradingService.calculateTotalScore(result);

        assertEquals(30, total);
        assertTrue(result.stream().allMatch(GradeDetailItem::getIsCorrect));
    }

    @Test
    @DisplayName("全部答错得0分")
    void allWrong_zeroScore() {
        List<Question> questions = List.of(
                buildQuestion(1L, QuestionType.SINGLE_CHOICE, "B", 5),
                buildQuestion(2L, QuestionType.MULTIPLE_CHOICE, "A,B,C", 10),
                buildQuestion(3L, QuestionType.TRUE_FALSE, "TRUE", 5),
                buildQuestion(4L, QuestionType.FILL_IN_BLANK, "Object", 10)
        );
        Map<Long, String> answers = Map.of(
                1L, "A",
                2L, "A,D",
                3L, "FALSE",
                4L, "String"
        );

        List<GradeDetailItem> result = gradingService.gradeSubmission(questions, answers);
        int total = gradingService.calculateTotalScore(result);

        assertEquals(0, total);
        assertTrue(result.stream().noneMatch(GradeDetailItem::getIsCorrect));
    }

    // ============ 辅助方法 ============

    private Question buildQuestion(Long id, QuestionType type, String correctAnswer, int score) {
        Question q = new Question();
        q.setId(id);
        q.setContent("测试题目 " + id);
        q.setType(type);
        q.setCorrectAnswer(correctAnswer);
        q.setScore(score);
        return q;
    }
}
