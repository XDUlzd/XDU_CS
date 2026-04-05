package com.bus_safety_management.dto.user;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequestDTO {
    @NotBlank(message = "用户ID不能为空") // 约束：登录账号必须非空
    private String userId;  // 登录账号（如DR001、ADMIN）

    @NotBlank(message = "密码不能为空") // 约束：密码必须非空
    private String password;  // 登录密码
}