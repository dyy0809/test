package com.exam.online.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 每题评分详情
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GradeDetailItem {

    private Long questionId;

    /** 题目内容 */
    private String questionContent;

    /** 题目类型 */
    private String questionType;

    /** 用户答案 */
    private String userAnswer;

    /** 正确答案 */
    private String correctAnswer;

    /** 是否正确 */
    private Boolean isCorrect;

    /** 得分 */
    private Integer earnedScore;

    /** 该题满分 */
    private Integer fullScore;
}
