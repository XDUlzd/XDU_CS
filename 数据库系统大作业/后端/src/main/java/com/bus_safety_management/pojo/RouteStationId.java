package com.bus_safety_management.pojo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

/**
 * 线路站点关系表复合主键类
 */
@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RouteStationId implements Serializable {
    private static final long serialVersionUID = 1L;

    @Column(name = "route_id", length = 10)
    private String routeId;

    @Column(name = "station_id", length = 10)
    private String stationId;

    /**
     * 手动实现equals和hashCode确保复合主键比较正确
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RouteStationId that = (RouteStationId) o;
        return Objects.equals(routeId, that.routeId) &&
                Objects.equals(stationId, that.stationId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(routeId, stationId);
    }

    /**
     * 为了方便调试，重写toString方法
     */
    @Override
    public String toString() {
        return "RouteStationId{" +
                "routeId='" + routeId + '\'' +
                ", stationId='" + stationId + '\'' +
                '}';
    }
}