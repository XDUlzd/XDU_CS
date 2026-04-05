package com.bus_safety_management.controller;

import com.bus_safety_management.dto.statistics.TeamViolationStatsDTO;
import com.bus_safety_management.pojo.ResponseMessage;
import com.bus_safety_management.service.IStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.bus_safety_management.service.IAuthService;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/stats")
public class StatisticsController {

    @Autowired
    private IStatisticsService statisticsService;

    @Autowired // 【新增注入】
    private IAuthService authService; // 用于获取队长的车队ID
    /**
     * 查询车队违章统计信息
     * 权限：管理员 (ADMIN), 队长 (CAPTAIN)
     */
    // StatisticsController.java

    @GetMapping("/team/{teamId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CAPTAIN')")
    public ResponseMessage<TeamViolationStatsDTO> getTeamViolationStats(
            @PathVariable String teamId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime, // 【新增时间参数】
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,   // 【新增时间参数】
            jakarta.servlet.http.HttpServletRequest request
    ) {
        // 1. 从请求属性中安全提取当前用户的身份信息 (不变)
        String currentUserId = (String) request.getAttribute("currentUserId");
        String currentUserRole = (String) request.getAttribute("currentUserRole");

        // 2. 【核心权限检查】 (不变)
        if ("CAPTAIN".equals(currentUserRole)) {
            String captainTeamId = authService.getTeamIdByUserId(currentUserId);
            if (!teamId.equals(captainTeamId)) {
                throw new org.springframework.security.access.AccessDeniedException(
                        "权限不足：队长只能查询自己车队（ID: " + captainTeamId + "）的违章统计信息"
                );
            }
        }

        // 3. 调用 Service (传递时间参数)
        TeamViolationStatsDTO dto = statisticsService.getTeamViolationStats(
                teamId,
                startTime,
                endTime // 【传递时间参数】
        );
        return ResponseMessage.success(dto);
    }
}