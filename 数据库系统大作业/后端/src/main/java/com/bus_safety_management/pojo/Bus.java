package com.bus_safety_management.pojo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "bus")
public class Bus {
    @Id
    @Column(name = "plate_no", length = 20, nullable = false)
    private String plateNo; // ✅ 必需，主键

    @Column(name = "route_id", length = 10, nullable = false)
    private String routeId; // ✅ 必需，外键（关联route.route_id）

    @Column(name = "seat_count", nullable = false)
    private Integer seatCount; // ✅ 必需（>0）

    @Column(name = "bus_status", length = 20)
    private String busStatus = "active"; // ❌ 可选，默认'active'

    @Column(name = "created_time", insertable = false, updatable = false)
    private LocalDateTime createdTime; // 🚫 自动生成，禁止插入
}