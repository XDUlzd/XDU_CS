package com.bus_safety_management.dto.basic;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class AddBusDTO {
    @NotBlank(message = "车牌号不能为空")
    private String plateNo; // 对应 Bus.plateNo

    @NotBlank(message = "所属线路ID不能为空")
    private String routeId; // 对应 Bus.routeId

    @NotNull(message = "座位数不能为空")
    @Positive(message = "座位数必须大于0")
    private Integer seatCount; // 对应 Bus.seatCount

}