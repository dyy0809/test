package com.exam.online.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 开始考试会话响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StartAttemptResponse {

    /** 会话ID */
    private Long attemptId;

    /** 考试标题 */
    private String examTitle;

    /** 本次抽到的题目数量 */
    private Integer questionCount;

    /** 考试时长（分钟） */
    private Integer durationMinutes;

    /** 试卷满分 */
    private Integer totalScore;
}
