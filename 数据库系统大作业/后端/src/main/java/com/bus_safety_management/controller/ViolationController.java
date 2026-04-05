// ViolationController.java
package com.bus_safety_management.controller;

import com.bus_safety_management.dto.violation.AddViolationRequestDTO;
import com.bus_safety_management.dto.violation.DriverAllViolationsDTO;
import com.bus_safety_management.dto.violation.UpdateViolationStatusDTO;
import com.bus_safety_management.dto.violation.ViolationResponseDTO;
import com.bus_safety_management.pojo.ResponseMessage;
import com.bus_safety_management.pojo.ViolationRecord;
import com.bus_safety_management.service.IViolationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/violation")
public class ViolationController {

    @Autowired
    private IViolationService violationService;

    /**
     * 录入违章记录
     * 权限：管理员 (ADMIN), 队长 (CAPTAIN), 路队长 (ROUTE_LEADER)
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'CAPTAIN', 'ROUTE_LEADER')")
// 注意：在方法参数中添加 HttpServletRequest request
    public ResponseMessage<Void> addViolation(@Validated @RequestBody AddViolationRequestDTO dto, HttpServletRequest request) {

        // 1. 【核心修改】：从请求属性中安全提取 JWT 过滤器设置的 userId
        // 假设您的 JwtAuthenticationFilter 中将 userId 设置为属性 "userId"
        String entryUserId = (String) request.getAttribute("currentUserId");
        String entryUserRole = (String) request.getAttribute("currentUserRole");

        if (entryUserId == null) {
            // 安全检查：理论上不应该发生，但最好处理
            return ResponseMessage.error("401:认证信息缺失，无法确定录入人。");
        }

        // 2. 将 DTO 和 安全提取的 entryUserId 一起传递给 Service
        violationService.addViolation(dto, entryUserId, entryUserRole);

        return ResponseMessage.success(null);
    }

    /**
     * 查询司机违章详情（包含数据权限控制）
     * 权限：所有用户 (但查询范围受限)
     */
    @GetMapping("/my-records")
    @PreAuthorize("hasAnyRole('ROUTE_LEADER', 'DRIVER')")
    public ResponseMessage<DriverAllViolationsDTO> getDriverViolations(HttpServletRequest request) {
        String currentUserId = (String) request.getAttribute("currentUserId");
        String currentUserRole = (String) request.getAttribute("currentUserRole");

        if (currentUserId == null || currentUserRole == null) {
            return ResponseMessage.error("401:未认证或权限信息缺失。");
        }

        // Service层将根据 currentUserId 和 currentUserRole 检查权限
        DriverAllViolationsDTO dto = violationService.getDriverViolations(currentUserId);
        return ResponseMessage.success(dto);
    }

    /**
     * 更新违章状态（处理/取消）
     * 权限：管理员 (ADMIN), 队长 (CAPTAIN)
     */
    @PutMapping("/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'CAPTAIN', 'ROUTE_LEADER')")
    public ResponseMessage<ViolationRecord> updateViolationStatus(@Validated @RequestBody UpdateViolationStatusDTO dto, HttpServletRequest request) {
        String entryUserId = (String) request.getAttribute("currentUserId");
        String entryUserRole = (String) request.getAttribute("currentUserRole");
        ViolationRecord record = violationService.updateViolationStatus(dto, entryUserId, entryUserRole);
        return ResponseMessage.success(record);
    }

    @GetMapping("/my-team-records") // URL中没有参数
    @PreAuthorize("hasRole('CAPTAIN')")
    public ResponseMessage<List<DriverAllViolationsDTO>> getMyTeamViolations(HttpServletRequest request) {
        String currentUserId = (String) request.getAttribute("currentUserId");

        // Service层会根据这个ID自动确定车队范围
        List<DriverAllViolationsDTO> records = violationService.getTeamViolations(currentUserId);

        return ResponseMessage.success(records);
    }


    @GetMapping("/my-route-records") // URL中没有参数
    @PreAuthorize("hasRole('ROUTE_LEADER')")
    public ResponseMessage<List<DriverAllViolationsDTO>> getMyRouteViolations(HttpServletRequest request) {
        String currentUserId = (String) request.getAttribute("currentUserId");

        // Service层会根据这个ID自动确定线路范围
        List<DriverAllViolationsDTO> records = violationService.getRouteViolations(currentUserId);

        return ResponseMessage.success(records);
    }

    @GetMapping("/driver/{driverId}/period")
    @PreAuthorize("hasAnyRole('ADMIN', 'CAPTAIN', 'ROUTE_LEADER', 'DRIVER')")
    public ResponseMessage<DriverAllViolationsDTO> getDriverViolationsByPeriod(
            @PathVariable String driverId,
            // 接收并格式化起始时间
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            // 接收并格式化结束时间
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            HttpServletRequest request
    ) {
        String currentUserId = (String) request.getAttribute("currentUserId");
        String currentUserRole = (String) request.getAttribute("currentUserRole");

        if (currentUserId == null || currentUserRole == null) {
            throw new org.springframework.security.access.AccessDeniedException("认证信息缺失");
        }

        // 调用 Service 层，将所有参数和身份信息传递进行权限校验
        DriverAllViolationsDTO dto = violationService.getDriverViolationsByPeriod(
                driverId,
                startTime,
                endTime,
                currentUserId,
                currentUserRole
        );
        return ResponseMessage.success(dto);
    }

    @GetMapping("/record/pending")
    @PreAuthorize("hasAnyRole('ADMIN', 'CAPTAIN', 'ROUTE_LEADER')")
    public ResponseMessage<List<ViolationResponseDTO>> getPendingDriverViolations(
            HttpServletRequest request
    ) {
        String currentUserId = (String) request.getAttribute("currentUserId");
        String currentUserRole = (String) request.getAttribute("currentUserRole");

        if (currentUserId == null || currentUserRole == null) {
            throw new org.springframework.security.access.AccessDeniedException("认证信息缺失");
        }

        // 调用 Service 层，将所有参数和身份信息传递进行权限校验
        List<ViolationResponseDTO> dto = violationService.getPendingDriverViolations(
                currentUserId,
                currentUserRole
        );
        return ResponseMessage.success(dto);
    }
}