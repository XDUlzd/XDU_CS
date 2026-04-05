package com.bus_safety_management.pojo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "team")
public class Team {
    @Id
    @Column(name = "team_id", length = 10, nullable = false)
    private String teamId; // ✅ 必需，主键

    @Column(name = "team_name", length = 50, nullable = false, unique = true)
    private String teamName; // ✅ 必需，唯一

    @Column(name = "contact_phone", length = 20, nullable = false)
    private String contactPhone; // ✅ 必需

    @Column(name = "address", length = 200)
    private String address; // ❌ 可选

    @Column(name = "created_time", insertable = false, updatable = false)
    private LocalDateTime createdTime; // 🚫 自动生成，禁止插入
}