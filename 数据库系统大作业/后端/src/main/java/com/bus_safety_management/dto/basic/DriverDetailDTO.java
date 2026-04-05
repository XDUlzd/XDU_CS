package com.bus_safety_management.dto.basic;

import lombok.Data;
import java.time.LocalDate;

@Data
public class DriverDetailDTO {
    private String driverId;  // 司机ID

    private String name;  // 姓名

    private String gender;  // 性别（M/F）

    private LocalDate hireDate;  // 入职日期

    private String driverStatus;  // 状态（active/inactive）

    private String phone;  // 电话（管理员可见，普通用户隐藏）

    private String routeName;  // 所属线路名称

    private String teamName;  // 所属车队名称

    private Boolean isRouteLeader;  // 是否路队长（true/false）
}