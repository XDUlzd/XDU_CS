package com.bus_safety_management.dto.violation;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ViolationResponseDTO {
    private String violationNumber;  // 违章编号（数据库自动生成）

    private String driverName;  // 司机姓名

    private String plateNo;  // 车牌号

    private String routeName;  // 所属线路名称

    private String typeName;  // 违章类型名称（如“闯红灯”）

    private Integer penaltyPoints;  // 扣分值

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime violationTime;  // 违章时间

    private String status;  // 状态（pending/processed/cancelled）
}