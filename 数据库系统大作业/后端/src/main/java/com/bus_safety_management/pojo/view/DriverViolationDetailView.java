package com.bus_safety_management.pojo.view;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Immutable;
import java.time.LocalDateTime;

/**
 * 视图：driver_violation_detail
 * 用途：查询某名司机在某个时间段的违章详细信息，包含完整上下文
 */
@Data
@Entity
@Immutable // 视图只读
@Table(name = "driver_violation_detail")
public class DriverViolationDetailView {
    @Id // 以violation_number作为视图主键（唯一）
    @Column(name = "violation_number", length = 20)
    private String violationNumber; // 违章编号

    @Column(name = "driver_id", length = 10)
    private String driverId; // 司机ID

    @Column(name = "driver_name", length = 50)
    private String driverName; // 司机姓名

    @Column(name = "route_name", length = 50)
    private String routeName; // 所属线路名称

    @Column(name = "team_name", length = 50)
    private String teamName; // 所属车队名称

    @Column(name = "violation_time")
    private LocalDateTime violationTime; // 违章时间

    @Column(name = "type_name", length = 30)
    private String typeName; // 违章类型名称

    @Column(name = "penalty_points")
    private Integer penaltyPoints; // 扣分数

    @Column(name = "description", columnDefinition = "TEXT")
    private String description; // 违章描述

    @Column(name = "station_name", length = 50)
    private String stationName; // 违章发生站点

    @Column(name = "status", length = 20)
    private String status; // 违章处理状态（pending/processed/cancelled）
}