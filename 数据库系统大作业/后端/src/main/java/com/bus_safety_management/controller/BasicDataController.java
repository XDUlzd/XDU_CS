package com.bus_safety_management.controller;

import com.bus_safety_management.dto.basic.*;
import com.bus_safety_management.pojo.*;
import com.bus_safety_management.service.IBasicDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.bus_safety_management.service.IAuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.access.AccessDeniedException;
import com.bus_safety_management.dto.profile.CaptainProfileDTO;
import com.bus_safety_management.pojo.view.DriverDetailView;
import com.bus_safety_management.dto.basic.AddBusDTO;

@RestController
@RequestMapping("/basic")
public class BasicDataController {

    @Autowired
    private IBasicDataService basicDataService;

    @Autowired // 【新增注入】
    private IAuthService authService;

    // --- 新增操作 (ADMIN, CAPTAIN) ---

    /**
     * 新增车队
     * 权限：仅管理员 (ADMIN)
     */
    @PostMapping("/team")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseMessage<Team> addTeam(@Validated @RequestBody AddTeamDTO dto) {
        Team team = basicDataService.addTeam(dto);
        return ResponseMessage.success(team);
    }

    /**
     * 新增线路
     * 权限：管理员 (ADMIN)
     */
    @PostMapping("/route")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseMessage<Route> addRoute(@Validated @RequestBody AddRouteDTO dto) {
        Route route = basicDataService.addRoute(dto);
        return ResponseMessage.success(route);
    }

    /**
     * 新增司机
     * 权限：管理员 (ADMIN)
     */
    @PostMapping("/driver")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseMessage<Driver> addDriver(@Validated @RequestBody AddDriverDTO dto) {
        Driver driver = basicDataService.addDriver(dto);
        return ResponseMessage.success(driver);
    }

    /**
     * 新增站点
     * 权限：管理员 (ADMIN)
     */
    @PostMapping("/station")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseMessage<Station> addStation(@Validated @RequestBody AddStationDTO dto) {
        Station station = basicDataService.addStation(dto);
        return ResponseMessage.success(station);
    }

    /**
     * 新增公交车
     * 权限：管理员 (ADMIN)
     */
    @PostMapping("/bus")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseMessage<Bus> addBus(@Validated @RequestBody AddBusDTO dto) {
        Bus bus = basicDataService.addBus(dto);
        return ResponseMessage.success(bus);
    }

    /**
     * 关联线路站点
     * 权限：管理员 (ADMIN)
     */
    @PostMapping("/route/station")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseMessage<RouteStation> addRouteStation(@Validated @RequestBody AddRouteStationDTO dto) {
        RouteStation routeStation = basicDataService.addRouteStation(dto);
        return ResponseMessage.success(routeStation);
    }

    /**
     * 新增队长
     * 权限：仅管理员 (ADMIN)
     */
    @PostMapping("/captain")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseMessage<Captain> addCaptain(@Validated @RequestBody AddCaptainDTO dto) {
        Captain captain = basicDataService.addCaptain(dto);
        return ResponseMessage.success(captain);
    }

    /**
     * 任命路队长
     * 权限：管理员 (ADMIN)
     */
    @PostMapping("/routeleader")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseMessage<RouteLeader> addRouteLeader(@Validated @RequestBody AddRouteLeaderDTO dto) {
        RouteLeader routeLeader = basicDataService.addRouteLeader(dto);
        return ResponseMessage.success(routeLeader);
    }

    // --- 查询操作 (ALL, ADMIN, CAPTAIN) ---

    /**
     * 查询某车队所有人员（司机、路队长、队长）
     * 权限：管理员 (ADMIN), 队长 (CAPTAIN)
     */
    @GetMapping("/team/{teamId}/personnel")
    @PreAuthorize("hasAnyRole('ADMIN', 'CAPTAIN')")
    public ResponseMessage<TeamPersonnelDTO> getTeamPersonnel(
            @PathVariable String teamId,
            HttpServletRequest request // 接收请求对象
    ) {
        // 1. 从请求属性中安全提取当前用户的身份信息
        String currentUserId = (String) request.getAttribute("currentUserId");
        String currentUserRole = (String) request.getAttribute("currentUserRole");

        // 2. 【核心权限检查】
        if ("CAPTAIN".equals(currentUserRole)) {
            // 只有在用户是 CAPTAIN 时才需要检查

            // 假设 IAuthService/IBasicDataService 提供了根据用户ID获取其关联车队ID的方法
            // 我们假设在 IAuthService 中新增一个方法：String getTeamIdByUserId(String userId);
            String captainTeamId = authService.getTeamIdByUserId(currentUserId);

            // 如果请求查询的车队ID与队长的车队ID不匹配
            if (!teamId.equals(captainTeamId)) {
                // 抛出权限拒绝异常，Spring Security 会将其转换为 403 Forbidden
                throw new AccessDeniedException("权限不足：队长只能查询自己车队（ID: " + captainTeamId + "）的人员信息。");
            }
        }

        // 如果是 ADMIN，或者 CAPTAIN 且 teamId 匹配，则通过检查，调用 service
        TeamPersonnelDTO dto = basicDataService.getTeamPersonnel(teamId);
        return ResponseMessage.success(dto);
    }

    /**
     * 查询某线路所有站点信息（按顺序）
     * 权限：所有用户
     */
    @GetMapping("/route/{routeId}/stations")
    @PreAuthorize("isAuthenticated()")
    public ResponseMessage<RouteStationDTO> getRouteStations(@PathVariable String routeId) {
        RouteStationDTO dto = basicDataService.getRouteStations(routeId);
        return ResponseMessage.success(dto);
    }

    private String getCurrentUserId(HttpServletRequest request) {
        String userId = (String) request.getAttribute("currentUserId");
        if (userId == null) {
            throw new AccessDeniedException("未认证或权限信息缺失。");
        }
        return userId;
    }

    // 1. 司机查询自己的档案
    @GetMapping("/driver")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseMessage<DriverDetailView> getDriverProfile(HttpServletRequest request) {
        String currentUserId = getCurrentUserId(request);
        // Service 返回 DriverDetailView，可以直接安全地转换
        DriverDetailView profile = (DriverDetailView) basicDataService.getBasicProfile(currentUserId, "DRIVER");
        return ResponseMessage.success(profile);
    }

    // 2. 路队长查询自己的档案 (返回 DriverDetailView)
    @GetMapping("/route-leader")
    @PreAuthorize("hasRole('ROUTE_LEADER')")
    public ResponseMessage<DriverDetailView> getRouteLeaderProfile(HttpServletRequest request) {
        String currentUserId = getCurrentUserId(request);

        // Service 返回 DriverDetailView，类型安全
        DriverDetailView profile = basicDataService.getBasicProfile(currentUserId, "ROUTE_LEADER");

        return ResponseMessage.success(profile);
    }

    // 3. 队长查询自己的档案 (包含车队和线路信息)
    @GetMapping("/captain")
    @PreAuthorize("hasRole('CAPTAIN')")
    public ResponseMessage<CaptainProfileDTO> getCaptainProfile(HttpServletRequest request) {
        String currentUserId = getCurrentUserId(request);
        // Service 返回 CaptainProfileDTO，可以直接安全地转换
        CaptainProfileDTO profile = (CaptainProfileDTO) basicDataService.getBasicProfile(currentUserId, "CAPTAIN");
        return ResponseMessage.success(profile);
    }
}