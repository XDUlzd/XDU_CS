package com.bus_safety_management.dto.user;

import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class LoginResponseDTO {
    private String userId;  // 登录账号

    private String userName;  // 用户姓名（如“张三”）

    @Pattern(regexp = "ADMIN|CAPTAIN|ROUTE_LEADER|DRIVER", message = "角色类型错误，必须是ADMIN/CAPTAIN/ROUTE_LEADER/DRIVER")
    private String role;  // 角色标识（约束：只能是指定的4种角色）

    private String token;
}