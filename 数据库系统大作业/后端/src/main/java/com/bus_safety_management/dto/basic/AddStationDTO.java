package com.bus_safety_management.dto.basic;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class AddStationDTO {
    @NotBlank(message = "站点ID不能为空") // 约束：站点ID必须非空
    private String stationId;  // 如ST001

    @NotBlank(message = "站点名称不能为空") // 约束：站点名称必须非空
    private String stationName;  // 如“科技路西口站”

    @NotBlank(message = "站点位置不能为空") // 约束：位置描述必须非空
    private String location;  // 如“科技路与丈八北路交叉口”

    @Pattern(regexp = "^active|inactive$", message = "状态错误，必须是active（启用）或inactive（停用）")
    private String stationStatus;  // 约束：只能是指定的两种状态
}