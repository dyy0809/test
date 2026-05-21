package com.exam.online.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 提交评分结果响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubmitResultResponse {

    private Long submissionId;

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

    /** 每题评分详情 */
    private List<GradeDetailItem> details;
}
