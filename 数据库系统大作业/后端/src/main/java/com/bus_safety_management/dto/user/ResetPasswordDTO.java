package com.bus_safety_management.dto.user;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ResetPasswordDTO {
    @NotBlank(message = "目标用户ID不能为空") // 约束：被重置的用户ID必须非空
    private String targetUserId;  // 被重置密码的用户ID

    private String newPassword = "123456";  // 新密码，默认123456（无强制约束，可选自定义）
}