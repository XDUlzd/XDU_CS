package com.bus_safety_management.dto.basic;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class AddTeamDTO {
    @NotBlank(message = "车队ID不能为空") // 约束：车队ID必须非空
    private String teamId;  // 如TM001

    @NotBlank(message = "车队名称不能为空") // 约束：车队名称必须非空
    private String teamName;  // 如“第一车队”

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "联系电话格式错误，必须是11位有效手机号")
    private String contactPhone;  // 车队联系电话（约束：符合手机号格式）

    private String address;  // 可选，车队地址（无强制约束）
}