package com.bus_safety_management.dto.basic;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AddRouteStationDTO {
    @NotBlank(message = "线路ID不能为空") // 约束：线路ID必须非空
    private String routeId;

    @NotBlank(message = "站点ID不能为空") // 约束：站点ID必须非空
    private String stationId;

    @Min(value = 1, message = "站点顺序不能小于1") // 约束：顺序必须≥1
    private Integer stationOrder;  // 同线路内顺序唯一（1、2、3...）
}