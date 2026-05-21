package com.exam.online.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 开始考试会话请求体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StartAttemptRequest {

    /** 考生姓名 */
    @NotBlank(message = "请输入姓名")
    private String userName;
}
