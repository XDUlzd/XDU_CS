package com.bus_safety_management.dto.violation;

import lombok.Data;
import java.util.List;

@Data
public class DriverAllViolationsDTO {
    private String driverId;  // 司机ID

    private String driverName;  // 司机姓名

    private Integer totalViolations;  // 总违章条数

    private Integer totalPenaltyPoints;  // 总扣分值

    private List<DriverViolationRecordDTO> violations;  // 所有违章记录
}