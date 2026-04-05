package com.bus_safety_management.service;

import com.bus_safety_management.dto.statistics.TeamViolationStatsDTO;
import java.time.LocalDateTime;

public interface IStatisticsService {
    TeamViolationStatsDTO getTeamViolationStats(
            String teamId,
            LocalDateTime startTime, // 【新增参数】
            LocalDateTime endTime    // 【新增参数】
    );
}