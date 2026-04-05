package com.bus_safety_management.pojo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "station")
public class Station {
    @Id
    @Column(name = "station_id", length = 10, nullable = false)
    private String stationId; // ✅ 必需，主键

    @Column(name = "station_name", length = 50, nullable = false, unique = true)
    private String stationName; // ✅ 必需，唯一

    @Column(name = "location", length = 100, nullable = false)
    private String location; // ✅ 必需

    @Column(name = "station_status", length = 20)
    private String stationStatus = "active"; // ❌ 可选，默认'active'

    @Column(name = "created_time", insertable = false, updatable = false)
    private LocalDateTime createdTime; // 🚫 自动生成，禁止插入
}