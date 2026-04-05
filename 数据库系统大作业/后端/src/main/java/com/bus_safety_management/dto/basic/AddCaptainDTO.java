package com.bus_safety_management.dto.basic;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import java.time.LocalDate;

@Data
public class AddCaptainDTO {
    @NotBlank(message = "队长ID不能为空")
    private String captainId;  // 队长ID，如CP001

    @NotBlank(message = "所属车队ID不能为空")
    private String teamId;  // 所属车队ID

    @NotBlank(message = "队长姓名不能为空")
    private String name;  // 队长姓名

    @Pattern(regexp = "^[MF]$", message = "性别格式错误，必须是M（男）或F（女）")
    private String gender;  // 性别

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式错误，必须是11位有效手机号")
    private String phone;  // 联系电话

    @NotNull(message = "入职日期不能为空")
    private LocalDate hireDate;  // 入职日期
}