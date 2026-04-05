package com.bus_safety_management.dto.basic;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AddRouteDTO {
    @NotBlank(message = "线路ID不能为空") // 约束：线路ID必须非空
    private String routeId;  // 如RT001

    @NotBlank(message = "线路名称不能为空") // 约束：线路名称必须非空
    private String routeName;  // 如“科技路环线”

    @NotBlank(message = "线路编号不能为空") // 约束：线路编号必须非空
    private String routeNumber;  // 如“K001”

    @NotBlank(message = "运营时间不能为空") // 约束：运营时间必须非空
    private String operateTime;  // 如“06:00-22:00”

    @NotBlank(message = "所属车队ID不能为空") // 约束：必须关联车队
    private String teamId;  // 关联车队表
}