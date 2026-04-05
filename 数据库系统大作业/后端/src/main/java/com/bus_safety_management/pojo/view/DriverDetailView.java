package com.bus_safety_management.pojo.view;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Immutable;
import java.time.LocalDate;

/**
 * 视图：driver_detail
 * 用途：查询某个车队下的司机基本信息，无需复杂JOIN
 */
@Data
@Entity
@Immutable // 视图只读
@Table(name = "driver_detail")
public class DriverDetailView {
    @Id // 以driver_id作为视图主键
    @Column(name = "driver_id", length = 10)
    private String driverId; // 司机ID

    @Column(name = "name", length = 50)
    private String name; // 司机姓名

    @Column(name = "gender", length = 1)
    private String gender; // 性别（M/F）

    @Column(name = "hire_date")
    private LocalDate hireDate; // 入职日期

    @Column(name = "driver_status", length = 20)
    private String driverStatus; // 司机状态（active/inactive/suspended）

    @Column(name = "phone", length = 20)
    private String phone; // 联系电话

    @Column(name = "route_id", length = 10)
    private String routeId; // 所属线路ID

    @Column(name = "route_name", length = 50)
    private String routeName; // 线路名称

    @Column(name = "route_number", length = 20)
    private String routeNumber; // 线路编号

    @Column(name = "team_id", length = 10)
    private String teamId; // 所属车队ID

    @Column(name = "team_name", length = 50)
    private String teamName; // 车队名称

    @Column(name = "is_route_leader")
    private Boolean isRouteLeader; // 是否为路队长（true/false）
}