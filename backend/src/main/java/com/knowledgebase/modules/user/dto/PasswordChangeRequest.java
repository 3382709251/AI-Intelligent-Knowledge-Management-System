package com.knowledgebase.modules.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PasswordChangeRequest {

    @NotBlank(message = "原密码不能为空")
    private String oldPassword;

    @NotBlank(message = "新密码不能为空")
    @jakarta.validation.constraints.Size(min = 6, max = 50, message = "密码长度 6-50 个字符")
    private String newPassword;
}
