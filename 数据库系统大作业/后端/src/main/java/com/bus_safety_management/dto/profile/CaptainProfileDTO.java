package com.bus_safety_management.dto.profile;

import lombok.Data;
import java.util.List;

@Data
public class CaptainProfileDTO {
    // 1. Captain 实体属性
    private String captainId;
    private String name;
    private String gender;
    private String phone;

    // 2. 团队信息
    private String teamId;
    private String teamName;

    // 3. 队内路线列表
    private List<RouteInfoDTO> routes;
}