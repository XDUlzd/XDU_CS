package com.bus_safety_management.service.impl;

import com.bus_safety_management.dto.violation.*;
import com.bus_safety_management.pojo.*;
import com.bus_safety_management.pojo.view.*;
import com.bus_safety_management.repository.*;
import com.bus_safety_management.service.IViolationService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.access.AccessDeniedException;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;

@Service
public class ViolationServiceImpl implements IViolationService {

    @Autowired private ViolationRecordRepository violationRecordRepository;
    @Autowired private DriverRepository driverRepository;
    @Autowired private BusRepository busRepository;
    @Autowired private RouteRepository routeRepository;
    @Autowired private ViolationTypeRepository violationTypeRepository;
    @Autowired private StationRepository stationRepository;
    @Autowired private SysUserRepository sysUserRepository;
    @Autowired private RouteLeaderRepository routeLeaderRepository;
    @Autowired private CaptainRepository captainRepository;
    @Autowired private DriverDetailViewRepository driverDetailViewRepository;

    @Override
    public void addViolation(AddViolationRequestDTO dto, String entryUserId, String entryUserRole) {
        // 验证司机存在
        if (!driverRepository.existsById(dto.getDriverId())) {
            throw new IllegalArgumentException("司机不存在");
        }
        // 验证车辆存在
        if (!busRepository.existsById(dto.getPlateNo())) {
            throw new IllegalArgumentException("车辆不存在");
        }
        // 验证线路存在
        if (!routeRepository.existsById(dto.getRouteId())) {
            throw new IllegalArgumentException("线路不存在");
        }
        // 验证违章类型存在
        if (!violationTypeRepository.existsById(dto.getTypeId())) {
            throw new IllegalArgumentException("违章类型不存在");
        }
        //验证司机和线路是否关联
        if (!driverRepository.existsByDriverIdAndRouteId(dto.getDriverId(), dto.getRouteId())) {
            throw new IllegalArgumentException("司机和线路不关联");
        }

        // 【核心修改 1】：验证录入用户存在。使用方法参数中传递的安全的 entryUserId。
        if (!sysUserRepository.existsById(entryUserId)) {
            // 理论上只有JWT Token无效或数据库数据不一致时才会触发
            throw new IllegalArgumentException("录入用户（Token中的用户）不存在");
        }

        // 如果提供了站点ID，验证站点存在
        if (dto.getStationId() != null && !dto.getStationId().isEmpty() && !stationRepository.existsById(dto.getStationId())) {
            throw new IllegalArgumentException("站点不存在");
        }

        DriverDetailView targetDriver = driverDetailViewRepository.findById(dto.getDriverId())
                .orElseThrow(() -> new IllegalArgumentException("司机不存在"));

        String role = entryUserRole.toUpperCase();

        // 1. 录入人是路队长 (ROUTE_LEADER)
        if ("ROUTE_LEADER".equals(role)) {
            // 获取当前路队长信息 (假设路队长表的主键是 leaderId/userId)
            RouteLeader routeLeader = routeLeaderRepository.findByLeaderId(entryUserId)
                    .orElseThrow(() -> new IllegalArgumentException("录入人（路队长）信息不存在"));
            String leaderRouteId = routeLeader.getRouteId(); // 路队长管辖的线路 ID

            // 校验目标司机是否属于路队长管辖的线路
            if (!targetDriver.getRouteId().equals(leaderRouteId)) {
                // 抛出权限不足异常
                throw new SecurityException("权限不足：路队长无权录入非本线路的司机违章记录。");
            }
        }

        // 2. 录入人是队长 (CAPTAIN)
        if ("CAPTAIN".equals(role)) {
            // 获取当前队长信息
            Captain captain = captainRepository.findByCaptainId(entryUserId)
                    .orElseThrow(() -> new IllegalArgumentException("录入人（队长）信息不存在"));
            String captainTeamId = captain.getTeamId(); // 队长管辖的车队 ID

            // 校验目标司机是否属于队长管辖的车队
            if (!targetDriver.getTeamId().equals(captainTeamId)) {
                // 抛出权限不足异常
                throw new SecurityException("权限不足：队长无权录入非本车队的司机违章记录。");
            }
        }

        ViolationRecord violationRecord = new ViolationRecord();
        // 复制 DTO 中所有与实体名称一致的属性 (driverId, plateNo, violationTime, description等)
        BeanUtils.copyProperties(dto, violationRecord);

        violationRecord.setEntryUserId(entryUserId);

        // 4. 保存实体到数据库
        violationRecordRepository.save(violationRecord);

        // 注意：violation_number, penalty_points, status 等字段
    }

    @Override
    public DriverAllViolationsDTO getDriverViolations(String driverId) {
        return buildDriverViolationDTO(driverId);
    }
    @Override
    public ViolationRecord updateViolationStatus(
            UpdateViolationStatusDTO dto,
            String currentUserId,
            String currentUserRole
    ) {
        // 1. 查找目标违章记录
        ViolationRecord violationRecord = violationRecordRepository.findByViolationNumber(dto.getViolationNumber())
                .orElseThrow(() -> new IllegalArgumentException("违章记录不存在"));

        String targetDriverId = violationRecord.getDriverId();

        // 2. 查找目标司机详细信息 (用于权限校验)
        DriverDetailView targetDriver = driverDetailViewRepository.findById(targetDriverId)
                .orElseThrow(() -> new IllegalArgumentException("违章记录关联的司机不存在"));


        // --- 权限校验 START ---
        String role = currentUserRole.toUpperCase();

        // ADMIN 角色跳过所有检查

        // 1. 录入人是路队长 (ROUTE_LEADER)
        if ("ROUTE_LEADER".equals(role)) {
            // 获取当前路队长信息
            RouteLeader routeLeader = routeLeaderRepository.findByLeaderId(currentUserId)
                    .orElseThrow(() -> new IllegalArgumentException("操作人（路队长）信息不存在"));
            String leaderRouteId = routeLeader.getRouteId();

            // 校验目标司机是否属于路队长管辖的线路
            if (!targetDriver.getRouteId().equals(leaderRouteId)) {
                // 抛出权限不足异常
                throw new SecurityException("权限不足：路队长无权处理非本线路司机的违章记录");
            }
        }

        // 2. 录入人是队长 (CAPTAIN)
        if ("CAPTAIN".equals(role)) {
            // 获取当前队长信息
            Captain captain = captainRepository.findByCaptainId(currentUserId)
                    .orElseThrow(() -> new IllegalArgumentException("操作人（队长）信息不存在"));
            String captainTeamId = captain.getTeamId();

            // 校验目标司机是否属于队长管辖的车队
            if (!targetDriver.getTeamId().equals(captainTeamId)) {
                // 抛出权限不足异常
                throw new SecurityException("权限不足：队长无权处理非本车队司机的违章记录");
            }
        }
        // --- 权限校验 END ---

        // 3. 执行状态更新
        violationRecord.setStatus(dto.getStatus());

        // 4. 保存并返回
        return violationRecordRepository.save(violationRecord);
    }

    /**
     * 队内违章查询 (仅限队长)
     */
    public List<DriverAllViolationsDTO> getTeamViolations(String captainId) {
        // 1. 查找队长管辖范围
        Captain captain = captainRepository.findByCaptainId(captainId)
                .orElseThrow(() -> new AccessDeniedException("当前用户不是有效的队长。"));
        String teamId = captain.getTeamId();

        // 2. 查找该车队下的所有司机 (使用 DriverDetailView)
        List<DriverDetailView> drivers = driverDetailViewRepository.findByTeamId(teamId);

        // 3. 遍历并组装每个司机的违章记录
        List<DriverAllViolationsDTO> result = new ArrayList<>();
        for (DriverDetailView driver : drivers) {
            // 复用之前的逻辑来查询和组装单个司机的DTO
            DriverAllViolationsDTO dto = buildDriverViolationDTO(driver.getDriverId());
            result.add(dto);
        }
        return result;
    }

    /**
     * 线路内违章查询 (仅限路队长)
     */
    public List<DriverAllViolationsDTO> getRouteViolations(String routeLeaderId) {
        // 1. 查找路队长管辖范围
        RouteLeader routeLeader = routeLeaderRepository.findByLeaderId(routeLeaderId)
                .orElseThrow(() -> new AccessDeniedException("当前用户不是有效的路队长。"));
        String routeId = routeLeader.getRouteId();

        // 2. 查找该线路下的所有司机 (使用 DriverDetailView)
        List<DriverDetailView> drivers = driverDetailViewRepository.findByRouteId(routeId);

        // 3. 遍历并组装
        List<DriverAllViolationsDTO> result = new ArrayList<>();
        for (DriverDetailView driver : drivers) {
            DriverAllViolationsDTO dto = buildDriverViolationDTO(driver.getDriverId());
            result.add(dto);
        }
        return result;
    }

    private DriverAllViolationsDTO buildDriverViolationDTO(String driverId) {

        final String EXCLUDED_STATUS = "cancelled";
        // 1. 获取司机详情 (用于 DTO 中的姓名/ID)
        DriverDetailView driver = driverDetailViewRepository.findById(driverId)
                .orElseThrow(() -> new IllegalArgumentException("司机不存在或信息不全"));

        // 2. 查询该司机的全部违章记录
        List<ViolationRecord> violations = violationRecordRepository
                .findByDriverIdAndStatusNot(driverId, EXCLUDED_STATUS);

        // 3. 计算统计数据
        int totalViolations = violations.size();
        int totalPenaltyPoints = violations.stream()
                .mapToInt(ViolationRecord::getPenaltyPoints)
                .sum();

        // 4. 组装详细违章列表 DTO
        List<DriverViolationRecordDTO> violationDTOs = new ArrayList<>();
        for (ViolationRecord violation : violations) {
            DriverViolationRecordDTO dto = new DriverViolationRecordDTO();
            BeanUtils.copyProperties(violation, dto);

            // 设置违章类型名称
            ViolationType violationType = violationTypeRepository.findById(violation.getTypeId()).orElse(null);
            if (violationType != null) {
                dto.setTypeName(violationType.getTypeName());
            }

            // 设置站点名称（如果有）
            if (violation.getStationId() != null) {
                Station station = stationRepository.findById(violation.getStationId()).orElse(null);
                if (station != null) {
                    dto.setStationName(station.getStationName());
                }
            }
            violationDTOs.add(dto);
        }

        // 5. 构建并返回最终结果 DTO
        DriverAllViolationsDTO result = new DriverAllViolationsDTO();
        result.setDriverId(driverId);
        result.setDriverName(driver.getName()); // 从视图获取姓名
        result.setTotalViolations(totalViolations);
        result.setTotalPenaltyPoints(totalPenaltyPoints);
        result.setViolations(violationDTOs);

        return result;
    }

    // ... (顶部导入和 @Autowired 注入不变) ...
// ... (其他 Service 方法实现不变) ...

    @Override
    public DriverAllViolationsDTO getDriverViolationsByPeriod(
            String targetDriverId,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String currentUserId,
            String currentUserRole
    ) {
        // 0. 检查目标司机是否存在
        DriverDetailView targetDriver = driverDetailViewRepository.findById(targetDriverId)
                .orElseThrow(() -> new IllegalArgumentException("查询的司机不存在"));

        String role = currentUserRole.toUpperCase();

        // 1. 【核心权限校验】ADMIN 可查所有，其他角色需要验证管辖范围或本人
        boolean isAdmin = "ADMIN".equals(role);
        boolean isSelf = currentUserId.equals(targetDriverId);
        boolean hasPermission = isAdmin; // 默认管理员有权限

        if (!isAdmin) {
            // A. 路队长 (ROUTE_LEADER) 权限检查
            if ("ROUTE_LEADER".equals(role)) {
                RouteLeader routeLeader = routeLeaderRepository.findByLeaderId(currentUserId)
                        .orElseThrow(() -> new AccessDeniedException("当前用户不是有效的路队长"));
                if (targetDriver.getRouteId().equals(routeLeader.getRouteId())) {
                    hasPermission = true; // 查本线路
                }
            }

            // B. 队长 (CAPTAIN) 权限检查
            else if ("CAPTAIN".equals(role)) {
                Captain captain = captainRepository.findByCaptainId(currentUserId)
                        .orElseThrow(() -> new AccessDeniedException("当前用户不是有效的队长"));
                if (targetDriver.getTeamId().equals(captain.getTeamId())) {
                    hasPermission = true; // 查本车队
                }
            }

            // C. 司机 (DRIVER) 权限检查
            else if ("DRIVER".equals(role) && isSelf) {
                hasPermission = true; // 司机只能查自己
            }

            // 如果权限不匹配，则抛出拒绝异常
            if (!hasPermission) {
                throw new AccessDeniedException("权限不足：您无权查询该司机（ID: " + targetDriverId + "）的违章记录。");
            }
        }


        // 2. 【数据查询和组装】权限通过后，调用方法构建 DTO
        return buildDriverViolationDTOByPeriod(targetDriverId, startTime, endTime, targetDriver);
    }


    // 用于构建 DTO，且包含时间范围查询
    private DriverAllViolationsDTO buildDriverViolationDTOByPeriod(
            String driverId,
            LocalDateTime startTime,
            LocalDateTime endTime,
            DriverDetailView driver // 直接传入已查询的 driver 详情
    ) {
        final String EXCLUDED_STATUS = "cancelled";

        // 1. 查询该司机在时间段内的非取消违章记录
        List<ViolationRecord> violations = violationRecordRepository
                .findByDriverIdAndViolationTimeBetweenAndStatusNot(driverId, startTime, endTime, EXCLUDED_STATUS);

        // 2. 计算统计数据
        int totalViolations = violations.size();
        int totalPenaltyPoints = violations.stream()
                .mapToInt(ViolationRecord::getPenaltyPoints)
                .sum();

        // 3. 组装详细违章列表 DTO (复用原有的逻辑)
        List<DriverViolationRecordDTO> violationDTOs = new ArrayList<>();
        for (ViolationRecord violation : violations) {
            DriverViolationRecordDTO dto = new DriverViolationRecordDTO();
            BeanUtils.copyProperties(violation, dto);

            // 设置违章类型名称
            ViolationType violationType = violationTypeRepository.findById(violation.getTypeId()).orElse(null);
            if (violationType != null) {
                dto.setTypeName(violationType.getTypeName());
            }

            // 设置站点名称（如果有）
            if (violation.getStationId() != null) {
                Station station = stationRepository.findById(violation.getStationId()).orElse(null);
                if (station != null) {
                    dto.setStationName(station.getStationName());
                }
            }
            violationDTOs.add(dto);
        }

        // 4. 构建并返回最终结果 DTO
        DriverAllViolationsDTO result = new DriverAllViolationsDTO();
        result.setDriverId(driverId);
        result.setDriverName(driver.getName()); // 使用传入的 driver 详情
        result.setTotalViolations(totalViolations);
        result.setTotalPenaltyPoints(totalPenaltyPoints);
        result.setViolations(violationDTOs);

        return result;
    }

    @Override
    public List<ViolationResponseDTO> getPendingDriverViolations(String currentUserId, String currentUserRole){

        String role = currentUserRole.toUpperCase();
        List<ViolationRecord> pendingViolations = new ArrayList<>();
        final String PENDING_STATUS = "pending";

        // 1. 录入人是管理员（ADMIN）
        if("ADMIN".equals(role)){
            // 管理员可以查看所有待处理记录
            pendingViolations = violationRecordRepository.findByStatus(PENDING_STATUS);
        }

        // 2. 录入人是队长 (CAPTAIN)
        else if ("CAPTAIN".equals(role)) {
            // 必须先获取队长管理的全部车队ID
            Captain captain = captainRepository.findByCaptainId(currentUserId)
                    .orElseThrow(() -> new AccessDeniedException("当前用户不是有效的队长。"));
            String teamId = captain.getTeamId();

            // 查找该车队下的所有司机
            List<DriverDetailView> driversInTeam = driverDetailViewRepository.findByTeamId(teamId);
            List<String> driverIds = driversInTeam.stream()
                    .map(DriverDetailView::getDriverId)
                    .toList();

            if (!driverIds.isEmpty()) {
                // 根据司机ID列表和状态筛选 PENDING 记录
                pendingViolations = violationRecordRepository.findByDriverIdInAndStatus(driverIds, PENDING_STATUS);
            }
        }

        // 3. 录入人是路队长 (ROUTE_LEADER)
        else if ("ROUTE_LEADER".equals(role)) {
            // 获取路队长管理的线路ID
            RouteLeader routeLeader = routeLeaderRepository.findByLeaderId(currentUserId)
                    .orElseThrow(() -> new AccessDeniedException("当前用户不是有效的路队长。"));
            String routeId = routeLeader.getRouteId();

            // 查找该线路下的所有司机
            List<DriverDetailView> driversInRoute = driverDetailViewRepository.findByRouteId(routeId);
            List<String> driverIds = driversInRoute.stream()
                    .map(DriverDetailView::getDriverId)
                    .toList();

            if (!driverIds.isEmpty()) {
                // 根据司机ID列表和状态筛选 PENDING 记录
                pendingViolations = violationRecordRepository.findByDriverIdInAndStatus(driverIds, PENDING_STATUS);
            }
        }

        // 4. 其他角色（如 DRIVER）无权查看待处理列表，返回空列表或抛出异常
        else {
            throw new AccessDeniedException("权限不足：该用户角色无权查看待处理违章列表。");
        }

        // 5. 将实体类转换成 DTO
        List<ViolationResponseDTO> violationDTOs = new ArrayList<>();
        for (ViolationRecord record : pendingViolations) {
            violationDTOs.add(convertToResponseDTO(record));
        }

        return violationDTOs;
    }

    /**
     * 辅助方法：将 ViolationRecord 实体转换为 ViolationResponseDTO
     */
    private ViolationResponseDTO convertToResponseDTO(ViolationRecord violationRecord) {
        // 假设 ViolationResponseDTO 结构与 DriverViolationRecordDTO 类似
        ViolationResponseDTO dto = new ViolationResponseDTO();

        // 复制基础属性
        BeanUtils.copyProperties(violationRecord, dto);

        // 1. 获取司机姓名 (从视图获取)
        DriverDetailView driver = driverDetailViewRepository.findById(violationRecord.getDriverId()).orElse(null);
        if (driver != null) {
            // 假设 ViolationResponseDTO 有 setDriverName 方法
            dto.setDriverName(driver.getName());
        }

        // 2. 设置违章类型名称
        ViolationType violationType = violationTypeRepository.findById(violationRecord.getTypeId()).orElse(null);
        if (violationType != null) {
            // 假设 ViolationResponseDTO 有 setTypeName 方法
            dto.setTypeName(violationType.getTypeName());
        }

        // 3. 设置线路名称
        Route route = routeRepository.findById(violationRecord.getRouteId()).orElse(null);
        if (route != null) {
            // 假设 ViolationResponseDTO 有 setStationName 方法
            dto.setRouteName(route.getRouteName());
        }

        return dto;
    }
}