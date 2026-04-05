package com.bus_safety_management.repository;

import com.bus_safety_management.pojo.RouteStation;
import com.bus_safety_management.pojo.RouteStationId;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RouteStationRepository extends CrudRepository<RouteStation, RouteStationId> {
    // 修改查询方法，通过复合主键的ID属性查询
    List<RouteStation> findByIdRouteIdOrderByStationOrder(String routeId);

    // 修改存在性检查方法
    boolean existsByIdRouteIdAndIdStationId(String routeId, String stationId);

    boolean existsByIdRouteIdAndStationOrder(String routeId, Integer stationOrder);
}