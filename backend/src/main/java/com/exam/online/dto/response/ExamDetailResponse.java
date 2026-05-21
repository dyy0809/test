package com.exam.online.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 考试详情响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamDetailResponse {

    private Long id;

    /** 考试名称 */
    private String title;

    /** 考试描述 */
    private String description;

    /** 考试时长（分钟） */
    private Integer durationMinutes;

    /** 总分 */
    private Integer totalScore;

    /** 题目数量 */
    private Integer questionCount;
}
