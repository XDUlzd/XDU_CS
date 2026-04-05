package com.bus_safety_management.dto.violation;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DriverViolationRecordDTO {
    private String violationNumber;  // 违章编号

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime violationTime;  // 违章时间

    private String typeName;  // 违章类型名称

    private Integer penaltyPoints;  // 扣分值

    private String stationName;  // 可选，违章站点名称

    private String status;  // 违章状态

    private String description;  // 可选，违章描述
}