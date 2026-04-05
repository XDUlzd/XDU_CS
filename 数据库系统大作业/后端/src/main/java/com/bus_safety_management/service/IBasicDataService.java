// IBasicDataService.java
package com.bus_safety_management.service;

import com.bus_safety_management.dto.basic.*;
import com.bus_safety_management.pojo.*;

public interface IBasicDataService {
    Bus addBus(AddBusDTO dto);
    // 新增操作
    Team addTeam(AddTeamDTO dto);
    Driver addDriver(AddDriverDTO dto);
    Route addRoute(AddRouteDTO dto);
    Station addStation(AddStationDTO dto);
    RouteStation addRouteStation(AddRouteStationDTO dto);
    Captain addCaptain(AddCaptainDTO dto);
    RouteLeader addRouteLeader(AddRouteLeaderDTO dto);

    // 查询操作
    TeamPersonnelDTO getTeamPersonnel(String teamId);
    RouteStationDTO getRouteStations(String routeId);

    <T> T getBasicProfile(String userId, String role);
}