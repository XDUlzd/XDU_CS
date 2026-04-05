package com.bus_safety_management.dto.basic;

import lombok.Data;
import java.util.List;

@Data
public class RouteStationDTO {
    private String routeId;  // 线路ID

    private String routeName;  // 线路名称

    private String operateTime;  // 运营时间

    private List<StationSimpleDTO> stations;  // 途经站点列表

    // 内部类：站点简化信息
    @Data
    public static class StationSimpleDTO {
        private Integer stationOrder;  // 站点顺序
        private String stationId;  // 站点ID
        private String stationName;  // 站点名称
        private String location;  // 站点位置
    }
}