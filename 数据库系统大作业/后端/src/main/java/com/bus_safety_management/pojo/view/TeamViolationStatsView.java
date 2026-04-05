package com.bus_safety_management.pojo.view;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Immutable;

/**
 * 视图：team_violation_stats
 * 用途：查询某个车队在某个时间段的违章统计，支持管理层绩效分析
 */
@Data
@Entity
@Immutable // 视图只读
@Table(name = "team_violation_stats")
public class TeamViolationStatsView {
    @Id // 以team_id作为视图主键
    @Column(name = "team_id", length = 10)
    private String teamId; // 车队ID

    @Column(name = "team_name", length = 50)
    private String teamName; // 车队名称

    @Column(name = "total_violations")
    private Long totalViolations; // 总违章次数

    @Column(name = "total_penalty_points")
    private Integer totalPenaltyPoints; // 总扣分
}