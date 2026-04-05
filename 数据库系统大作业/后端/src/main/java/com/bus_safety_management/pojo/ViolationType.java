package com.bus_safety_management.pojo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "violation_type")
public class ViolationType {
    @Id
    @Column(name = "type_id", length = 10, nullable = false)
    private String typeId; // ✅ 必需，主键

    @Column(name = "type_name", length = 30, nullable = false, unique = true)
    private String typeName; // ✅ 必需，唯一

    @Column(name = "description", columnDefinition = "TEXT")
    private String description; // ❌ 可选

    @Column(name = "penalty_points")
    private Integer penaltyPoints = 1; // ❌ 可选，默认1

    @Column(name = "created_time", insertable = false, updatable = false)
    private LocalDateTime createdTime; // 🚫 自动生成，禁止插入
}