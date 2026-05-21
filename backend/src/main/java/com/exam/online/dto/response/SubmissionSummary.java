package com.exam.online.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 提交记录摘要（用于历史列表查询）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubmissionSummary {

    private Long submissionId;

    /** 考试ID */
    private Long examId;

    /** 考试名称 */
    private String examTitle;

    /** 考生姓名 */
    private String userName;

    /** 得分 */
    private Integer totalScore;

    /** 满分 */
    private Integer fullScore;

    /** 提交时间 */
    private LocalDateTime submitTime;
}
