package com.bus_safety_management.pojo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "route_leader")
public class RouteLeader {
    @Id
    @Column(name = "route_id", length = 10, nullable = false)
    private String routeId; // ✅ 必需，主键+外键（关联route.route_id）

    @Column(name = "leader_id", length = 10, nullable = false, unique = true)
    private String leaderId; // ✅ 必需，外键（关联driver.driver_id，唯一）

    @Column(name = "appointment_date", nullable = false)
    private LocalDate appointmentDate; // ✅ 必需

    @Column(name = "created_time", insertable = false, updatable = false)
    private LocalDateTime createdTime; // 🚫 自动生成，禁止插入
}