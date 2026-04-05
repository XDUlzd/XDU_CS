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
@Table(name = "driver")
public class Driver {
    @Id
    @Column(name = "driver_id", length = 10, nullable = false)
    private String driverId; // ✅ 必需，主键

    @Column(name = "name", length = 50, nullable = false)
    private String name; // ✅ 必需

    @Column(name = "gender", length = 1, nullable = false)
    private String gender; // ✅ 必需（'M'/'F'）

    @Column(name = "route_id", length = 10, nullable = false)
    private String routeId; // ✅ 必需，外键（关联route.route_id）

    @Column(name = "hire_date", nullable = false)
    private LocalDate hireDate; // ✅ 必需

    @Column(name = "driver_status", length = 20)
    private String driverStatus = "active"; // ❌ 可选，默认'active'

    @Column(name = "phone", length = 20, unique = true)
    private String phone; // ❌ 可选，唯一

    @Column(name = "created_time", insertable = false, updatable = false)
    private LocalDateTime createdTime; // 🚫 自动生成，禁止插入
}