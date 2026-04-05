package com.bus_safety_management.service.impl;

import com.bus_safety_management.dto.statistics.TeamViolationStatsDTO;
import com.bus_safety_management.pojo.Route;
import com.bus_safety_management.pojo.Team;
import com.bus_safety_management.pojo.ViolationRecord;
import com.bus_safety_management.pojo.ViolationType;
import com.bus_safety_management.repository.TeamRepository;
import com.bus_safety_management.repository.RouteRepository;
import com.bus_safety_management.repository.ViolationRecordRepository;
import com.bus_safety_management.repository.ViolationTypeRepository;
import com.bus_safety_management.service.IStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.stream.Collectors;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatisticsServiceImpl implements IStatisticsService {

    @Autowired private TeamRepository teamRepository;
    @Autowired private RouteRepository routeRepository;
    @Autowired private ViolationRecordRepository violationRecordRepository;
    @Autowired private ViolationTypeRepository violationTypeRepository;

    @Override
    public TeamViolationStatsDTO getTeamViolationStats(
            String teamId,
            LocalDateTime startTime,
            LocalDateTime endTime
    ) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new IllegalArgumentException("车队不存在"));

        // 1. 获取车队下所有线路 ID 列表
        List<String> routeIds = routeRepository.findByTeamId(teamId).stream()
                .map(Route::getRouteId)
                .collect(Collectors.toList());

        if (routeIds.isEmpty()) {
            // 如果车队下没有线路，直接返回空统计
            return new TeamViolationStatsDTO(teamId, team.getTeamName(), 0, 0, new HashMap<>());
        }

        // 2. 调用 Repository 方法，按线路 ID 列表和时间范围查询违章记录
        List<ViolationRecord> allViolations = violationRecordRepository
                .findByRouteIdInAndViolationTimeBetween(routeIds, startTime, endTime);

        // 3. 统计结果 (复用原有逻辑，但只处理非取消状态的记录)

        int totalViolations = 0;
        int totalPenaltyPoints = 0;
        Map<String, Integer> violationTypeStats = new HashMap<>();

        // 预加载所有违章类型名称，避免在循环中反复查询
        Map<String, String> typeIdToNameMap = new HashMap<>();
        violationTypeRepository.findAll().forEach(type -> {
            typeIdToNameMap.put(type.getTypeId(), type.getTypeName());
        });

        for (ViolationRecord violation : allViolations) {
            // 只统计非取消状态的违章
            if (!"cancelled".equals(violation.getStatus())) {
                totalViolations++;
                totalPenaltyPoints += violation.getPenaltyPoints();

                // 按违章类型统计
                String typeName = typeIdToNameMap.get(violation.getTypeId());
                if (typeName != null) {
                    violationTypeStats.put(typeName, violationTypeStats.getOrDefault(typeName, 0) + 1);
                }
            }
        }

        TeamViolationStatsDTO result = new TeamViolationStatsDTO();
        result.setTeamId(teamId);
        result.setTeamName(team.getTeamName());
        result.setTotalViolations(totalViolations);
        result.setTotalPenaltyPoints(totalPenaltyPoints);
        result.setViolationTypeStats(violationTypeStats);

        return result;
    }
}