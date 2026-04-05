package com.bus_safety_management.dto.basic;

import lombok.Data;
import java.util.List;

@Data
public class RoutePersonnelDTO {
    private String routeId;  // 线路ID

    private String routeName;  // 线路名称

    private List<PersonSimpleDTO> personnel;  // 线路人员列表

    // 内部类：人员简化信息
    @Data
    public static class PersonSimpleDTO {
        private String userId;  // 人员ID（司机ID/路队长ID）
        private String name;  // 姓名
        private String role;  // 角色（ROUTE_LEADER/DRIVER）
        private String phone;  // 可选，电话
    }
}