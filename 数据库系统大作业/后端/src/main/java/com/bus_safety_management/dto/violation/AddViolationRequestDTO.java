package com.bus_safety_management.dto.violation;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AddViolationRequestDTO {
    @NotBlank(message = "司机ID不能为空")
    private String driverId;  // 关联司机表

    @NotBlank(message = "车牌号不能为空")
    private String plateNo;  // 关联车辆表

    @NotBlank(message = "线路ID不能为空")
    private String routeId;  // 关联线路表

    @NotBlank(message = "违章类型ID不能为空")
    private String typeId;  // 关联违章类型表（如VT001=闯红灯）

    @NotNull(message = "违章时间不能为空")
    // 【日期格式修复】指定日期时间格式，解决 DateTimeParseException
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime violationTime;

    private String stationId;  // 可选，违章站点ID

    private String description;  // 可选，违章描述
}