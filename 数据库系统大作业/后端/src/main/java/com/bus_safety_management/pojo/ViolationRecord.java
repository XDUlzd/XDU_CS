package com.bus_safety_management.pojo;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "violation_record")
public class ViolationRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "record_id", insertable = false, updatable = false)
    private Long recordId; // 🚫 自增主键，禁止插入

    @Column(name = "violation_number", length = 20, unique = true, insertable = false)
    private String violationNumber; // 🚫 触发器生成，禁止插入

    @Column(name = "driver_id", length = 10, nullable = false)
    private String driverId; // ✅ 必需，外键（关联driver.driver_id）

    @Column(name = "plate_no", length = 20, nullable = false)
    private String plateNo; // ✅ 必需，外键（关联bus.plate_no）

    @Column(name = "route_id", length = 10, nullable = false)
    private String routeId; // ✅ 必需，外键（关联route.route_id）

    @Column(name = "station_id", length = 10)
    private String stationId; // ❌ 可选，外键（关联station.station_id）

    @Column(name = "type_id", length = 10, nullable = false)
    private String typeId; // ✅ 必需，外键（关联violation_type.type_id）

    @Column(name = "violation_time", nullable = false)
    private LocalDateTime violationTime; // ✅ 必需

    @Column(name = "entry_user_id", length = 10, nullable = false)
    private String entryUserId; // ✅ 必需，外键（关联sys_user.user_id）

    @Column(name = "description", columnDefinition = "TEXT")
    private String description; // ❌ 可选

    @Column(name = "penalty_points", insertable = false)
    private Integer penaltyPoints; // 🚫 触发器设置，禁止插入

    @Column(name = "status", length = 20, insertable = false)
    private String status; // 🚫 默认'pending'，禁止插入

    @Column(name = "created_time", insertable = false, updatable = false)
    private LocalDateTime createdTime; // 🚫 自动生成，禁止插入
}