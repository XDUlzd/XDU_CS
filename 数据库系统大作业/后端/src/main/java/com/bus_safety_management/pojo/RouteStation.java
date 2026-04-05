package com.bus_safety_management.pojo;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 线路站点关系表实体类
 */
@Data
@Entity
@Table(name = "route_station",
        uniqueConstraints = @UniqueConstraint(name = "uk_route_order", columnNames = {"route_id", "station_order"}))
public class RouteStation {

    /**
     * 复合主键
     */
    @EmbeddedId
    private RouteStationId id;

    /**
     * 站点顺序
     */
    @Column(name = "station_order", nullable = false)
    private Integer stationOrder;

    /**
     * 创建时间（自动生成）
     */
    @Column(name = "created_time", insertable = false, updatable = false)
    private LocalDateTime createdTime;

    // ========== 业务便利方法 ==========

    /**
     * 获取线路ID
     */
    public String getRouteId() {
        return id != null ? id.getRouteId() : null;
    }

    /**
     * 获取站点ID
     */
    public String getStationId() {
        return id != null ? id.getStationId() : null;
    }

    /**
     * 便捷构造方法
     */
    public static RouteStation of(String routeId, String stationId, Integer stationOrder) {
        RouteStation routeStation = new RouteStation();
        routeStation.setId(new RouteStationId(routeId, stationId));
        routeStation.setStationOrder(stationOrder);
        return routeStation;
    }

    /**
     * 便捷构造方法（使用已有主键对象）
     */
    public static RouteStation of(RouteStationId id, Integer stationOrder) {
        RouteStation routeStation = new RouteStation();
        routeStation.setId(id);
        routeStation.setStationOrder(stationOrder);
        return routeStation;
    }
}