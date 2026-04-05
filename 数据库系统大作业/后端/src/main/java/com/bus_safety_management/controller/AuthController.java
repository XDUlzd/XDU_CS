// AuthController.java
package com.bus_safety_management.controller;

import com.bus_safety_management.dto.user.LoginRequestDTO;
import com.bus_safety_management.dto.user.LoginResponseDTO;
import com.bus_safety_management.dto.user.ResetPasswordDTO;
import com.bus_safety_management.dto.user.UpdatePersonalDTO;
import com.bus_safety_management.pojo.ResponseMessage;
import com.bus_safety_management.pojo.SysUser;
import com.bus_safety_management.service.IAuthService;
import com.bus_safety_management.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.access.AccessDeniedException;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private IAuthService authService;

    @Autowired // 【新增注入】
    private JwtUtils jwtUtils;

    /**
     * 登录系统
     * 权限：所有人
     */
    @PostMapping("/login")
    public ResponseMessage<LoginResponseDTO> login(@Validated @RequestBody LoginRequestDTO dto) {
        SysUser user = authService.login(dto);

        String token = jwtUtils.generateToken(user.getUserId(), user.getUserType().toUpperCase());

        LoginResponseDTO response = new LoginResponseDTO();
        response.setUserId(user.getUserId());
        response.setUserName("TODO: 姓名映射");
        response.setRole(user.getUserType().toUpperCase());
        response.setToken(token);

        return ResponseMessage.success(response);
    }

    /**
     * 修改个人信息和密码
     * 权限：所有登录用户
     */
    @PutMapping("/personal")
    @PreAuthorize("isAuthenticated()")
    public ResponseMessage<Void> updatePersonal(@Validated @RequestBody UpdatePersonalDTO dto, HttpServletRequest request) {
        // 1. 从 Token 中获取当前登录用户的 ID
        String currentUserId = (String) request.getAttribute("currentUserId");

        if (currentUserId == null) {
            throw new AccessDeniedException("认证信息缺失，无法执行操作。");
        }

        // 2. 将用户ID和DTO一起传递给Service
        authService.updatePersonalInfo(currentUserId, dto);

        return ResponseMessage.success(null);
    }

    /**
     * 重置他人密码
     * 权限：仅管理员 (ADMIN)
     */
    @PutMapping("/password/reset")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseMessage<Void> resetPassword(@Validated @RequestBody ResetPasswordDTO dto) {
        authService.resetPassword(dto);
        return ResponseMessage.success(null);
    }
}