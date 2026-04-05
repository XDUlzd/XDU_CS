package com.bus_safety_management.dto.basic;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import java.time.LocalDate;

@Data
public class AddDriverDTO {
    @NotBlank(message = "司机ID不能为空") // 约束：司机ID必须非空
    private String driverId;  // 如DR001

    @NotBlank(message = "司机姓名不能为空") // 约束：姓名必须非空
    private String name;

    @Pattern(regexp = "^[MF]$", message = "性别格式错误，必须是M（男）或F（女）")
    private String gender;  // 约束：只能是M或F

    @NotNull(message = "入职日期不能为空") // 约束：入职日期必须非空（且不能为未来时间，业务层补充）
    private LocalDate hireDate;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式错误，必须是11位有效手机号")
    private String phone;  // 约束：符合手机号格式

    @NotBlank(message = "所属线路ID不能为空") // 约束：必须关联线路
    private String routeId;  // 关联线路表
}