package com.exam.online.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 单题答案项
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnswerItem {

    /** 题目ID */
    @NotNull(message = "题目ID不能为空")
    private Long questionId;

    /** 用户答案 */
    private String answer;
}
