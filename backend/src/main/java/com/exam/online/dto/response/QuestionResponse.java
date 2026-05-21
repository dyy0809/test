package com.exam.online.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 题目响应（不包含正确答案）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuestionResponse {

    private Long id;

    /** 题目内容 */
    private String content;

    /** 题目类型 */
    private String type;

    /** 选项列表（解析后的JSON数组） */
    private List<String> options;

    /** 该题分值 */
    private Integer score;
}
