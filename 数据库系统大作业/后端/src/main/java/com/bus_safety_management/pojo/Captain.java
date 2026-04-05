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
@Table(name = "captain")
public class Captain {
    @Id
    @Column(name = "captain_id", length = 10, nullable = false)
    private String captainId; // ✅ 必需，主键

    @Column(name = "team_id", length = 10, nullable = false, unique = true)
    private String teamId; // ✅ 必需，外键（关联team.team_id，唯一）

    @Column(name = "name", length = 50, nullable = false)
    private String name; // ✅ 必需

    @Column(name = "gender", length = 1, nullable = false)
    private String gender; // ✅ 必需（'M'/'F'）

    @Column(name = "phone", length = 20, nullable = false, unique = true)
    private String phone; // ✅ 必需，唯一

    @Column(name = "hire_date", nullable = false)
    private LocalDate hireDate; // ✅ 必需

    @Column(name = "created_time", insertable = false, updatable = false)
    private LocalDateTime createdTime; // 🚫 自动生成，禁止插入
}