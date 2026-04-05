package com.bus_safety_management.dto.basic;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class AddRouteLeaderDTO {
    @NotBlank(message = "线路ID不能为空")
    private String routeId;  // 线路ID

    @NotBlank(message = "路队长ID不能为空")
    private String leaderId;  // 路队长ID（必须是该线路的司机）

    @NotNull(message = "任命日期不能为空")
    private LocalDate appointmentDate;  // 任命日期
}