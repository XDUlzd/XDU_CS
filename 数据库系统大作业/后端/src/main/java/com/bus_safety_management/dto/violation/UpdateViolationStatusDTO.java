package com.bus_safety_management.dto.violation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UpdateViolationStatusDTO {
    @NotBlank(message = "违章编号不能为空") // 约束：必须指定要修改的违章
    private String violationNumber;

    @Pattern(regexp = "^pending|processed|cancelled$", message = "状态错误，必须是pending/processed/cancelled")
    private String status;  // 约束：只能是指定的三种状态

    private String remark;  // 可选，变更备注（无强制约束）
}