package com.bus_safety_management.dto.statistics;

import lombok.Data;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TeamViolationStatsDTO {
    private String teamId;  // 车队ID

    private String teamName;  // 车队名称

    private Integer totalViolations;  // 总违章次数（过滤已取消）

    private Integer totalPenaltyPoints;  // 总扣分值

    private Map<String, Integer> violationTypeStats;  // 各类型统计（如{"闯红灯":2, "未礼让":4}）
}