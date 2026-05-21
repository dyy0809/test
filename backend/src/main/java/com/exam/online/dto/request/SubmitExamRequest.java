package com.exam.online.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 提交考试答案请求体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubmitExamRequest {

    /** 考生姓名 */
    @NotBlank(message = "请输入姓名")
    private String userName;

    /** 答案列表 */
    @NotEmpty(message = "请至少回答一道题目")
    @Valid
    private List<AnswerItem> answers;
}
