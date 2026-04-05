package com.bus_safety_management.pojo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "sys_user")
public class SysUser {
    @Id
    @Column(name = "user_id", length = 10, nullable = false)
    private String userId; // ✅ 必需，主键

    @Column(name = "password", length = 100)
    private String password = "123456"; // ❌ 可选，默认'123456'

    @Column(name = "user_type", length = 20, nullable = false)
    private String userType; // ✅ 必需（'driver'/'route_leader'等）

    @Column(name = "user_status", length = 20)
    private String userStatus = "active"; // ❌ 可选，默认'active'

    @Column(name = "created_time", insertable = false, updatable = false)
    private LocalDateTime createdTime; // 🚫 自动生成，禁止插入
}