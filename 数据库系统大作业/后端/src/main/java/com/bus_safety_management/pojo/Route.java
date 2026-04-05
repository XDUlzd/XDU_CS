package com.bus_safety_management.pojo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "route")
public class Route {
    @Id
    @Column(name = "route_id", length = 10, nullable = false)
    private String routeId; // ✅ 必需，主键

    @Column(name = "team_id", length = 10, nullable = false)
    private String teamId; // ✅ 必需，外键（关联team.team_id）

    @Column(name = "route_name", length = 50, nullable = false)
    private String routeName; // ✅ 必需

    @Column(name = "route_number", length = 20, nullable = false)
    private String routeNumber; // ✅ 必需

    @Column(name = "operate_time", length = 50, nullable = false)
    private String operateTime; // ✅ 必需

    @Column(name = "created_time", insertable = false, updatable = false)
    private LocalDateTime createdTime; // 🚫 自动生成，禁止插入
}