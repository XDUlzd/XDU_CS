// BasicDataServiceImpl.java
package com.bus_safety_management.service.impl;

import com.bus_safety_management.dto.basic.*;
import com.bus_safety_management.pojo.*;
import com.bus_safety_management.repository.*;
import com.bus_safety_management.service.IBasicDataService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import com.bus_safety_management.dto.profile.CaptainProfileDTO;
import com.bus_safety_management.dto.profile.RouteInfoDTO;
import com.bus_safety_management.pojo.view.DriverDetailView;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BasicDataServiceImpl implements IBasicDataService {

    @Autowired private TeamRepository teamRepository;
    @Autowired private RouteRepository routeRepository;
    @Autowired private DriverRepository driverRepository;
    @Autowired private StationRepository stationRepository;
    @Autowired private RouteStationRepository routeStationRepository;
    @Autowired private CaptainRepository captainRepository;
    @Autowired private RouteLeaderRepository routeLeaderRepository;
    @Autowired private SysUserRepository sysUserRepository;
    @Autowired private DriverDetailViewRepository driverDetailViewRepository;
    @Autowired private BusRepository busRepository;

    @Override
    public Bus addBus(AddBusDTO dto) {
        // 1. 检查车牌号唯一性 (主键)
        if (busRepository.existsById(dto.getPlateNo())) {
            throw new IllegalArgumentException("车牌号已存在，请勿重复添加");
        }

        // 2. 检查线路是否存在 (外键校验)
        if (!routeRepository.existsById(dto.getRouteId())) {
            throw new IllegalArgumentException("所属线路不存在");
        }

        // 3. 复制属性并保存
        Bus bus = new Bus();
        // 注意：BusRepository 继承了 CrudRepository<Bus, String>
        BeanUtils.copyProperties(dto, bus);

        // 4. 保存并返回
        return busRepository.save(bus);
    }

    @Override
    public Team addTeam(AddTeamDTO dto) {
        if (teamRepository.existsById(dto.getTeamId())) {
            throw new IllegalArgumentException("车队ID已存在，请勿重复添加");
        }

        Team team = new Team();
        BeanUtils.copyProperties(dto, team);
        return teamRepository.save(team);
    }

    @Override
    public Driver addDriver(AddDriverDTO dto) {
        if (!routeRepository.existsById(dto.getRouteId())) {
            throw new IllegalArgumentException("线路不存在");
        }

        if (driverRepository.existsById(dto.getDriverId())) {
            throw new IllegalArgumentException("司机ID已存在，请勿重复添加");
        }

        Driver driver = new Driver();
        BeanUtils.copyProperties(dto, driver);

        // 创建对应的用户账号
        SysUser user = new SysUser();
        user.setUserId(dto.getDriverId());
        user.setPassword("123456");
        user.setUserType("driver");
        sysUserRepository.save(user);

        return driverRepository.save(driver);
    }

    @Override
    public Route addRoute(AddRouteDTO dto) {
        if (!teamRepository.existsById(dto.getTeamId())) {
            throw new IllegalArgumentException("车队不存在");
        }
        if (routeRepository.existsById(dto.getRouteId())) {
            throw new IllegalArgumentException("路线ID已存在，请勿重复添加。");
        }
        Route route = new Route();
        BeanUtils.copyProperties(dto, route);
        return routeRepository.save(route);
    }

    @Override
    public Station addStation(AddStationDTO dto) {
        if (stationRepository.existsById(dto.getStationId())) {
            throw new IllegalArgumentException("站点ID已存在，请勿重复添加");
        }

        Station station = new Station();
        BeanUtils.copyProperties(dto, station);
        return stationRepository.save(station);
    }

    @Override
    public RouteStation addRouteStation(AddRouteStationDTO dto) {
        if (!routeRepository.existsById(dto.getRouteId())) {
            throw new IllegalArgumentException("线路不存在");
        }
        if (!stationRepository.existsById(dto.getStationId())) {
            throw new IllegalArgumentException("站点不存在");
        }

        if (routeStationRepository.existsByIdRouteIdAndIdStationId(dto.getRouteId(), dto.getStationId())) {
            throw new IllegalArgumentException("该线路已关联此站点");
        }

        if (routeStationRepository.existsByIdRouteIdAndStationOrder(dto.getRouteId(), dto.getStationOrder())) {
            throw new IllegalArgumentException("插入失败：该线路中站点的序号 [" + dto.getStationOrder() + "] 已被占用");
        }

        RouteStation routeStation = RouteStation.of(dto.getRouteId(), dto.getStationId(), dto.getStationOrder());
        return routeStationRepository.save(routeStation);
    }
    @Override
    public Captain addCaptain(AddCaptainDTO dto) {
        if (!teamRepository.existsById(dto.getTeamId())) {
            throw new IllegalArgumentException("车队不存在");
        }
        if (captainRepository.existsByTeamId(dto.getTeamId())) {
            throw new IllegalArgumentException("该车队已有队长");
        }
        if (captainRepository.existsById(dto.getCaptainId())) {
            throw new IllegalArgumentException("队长ID已存在，请勿重复添加");
        }
        Captain captain = new Captain();
        BeanUtils.copyProperties(dto, captain);

        // 创建对应的用户账号
        SysUser user = new SysUser();
        user.setUserId(dto.getCaptainId());
        user.setPassword("123456");
        user.setUserType("captain");
        sysUserRepository.save(user);

        return captainRepository.save(captain);
    }

    @Override
    public RouteLeader addRouteLeader(AddRouteLeaderDTO dto) {
        if (!routeRepository.existsById(dto.getRouteId())) {
            throw new IllegalArgumentException("线路不存在");
        }
        Driver driver = driverRepository.findById(dto.getLeaderId())
                .orElseThrow(() -> new IllegalArgumentException("司机不存在"));
        if (!driver.getRouteId().equals(dto.getRouteId())) {
            throw new IllegalArgumentException("该司机不属于此线路");
        }

        if (routeLeaderRepository.existsByRouteId(dto.getRouteId())) {
            throw new IllegalArgumentException("插入失败：该线路已存在路队长");
        }

        RouteLeader routeLeader = new RouteLeader();
        BeanUtils.copyProperties(dto, routeLeader);

        // 更新用户类型为route_leader
        SysUser user = sysUserRepository.findById(dto.getLeaderId())
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        user.setUserType("route_leader");
        sysUserRepository.save(user);

        return routeLeaderRepository.save(routeLeader);
    }

    @Override
    public TeamPersonnelDTO getTeamPersonnel(String teamId) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new IllegalArgumentException("车队不存在"));

        TeamPersonnelDTO result = new TeamPersonnelDTO();
        result.setTeamId(teamId);
        result.setTeamName(team.getTeamName());

        List<TeamPersonnelDTO.PersonSimpleDTO> personnel = new ArrayList<>();

        // 添加队长
        captainRepository.findByTeamId(teamId).ifPresent(captain -> {
            TeamPersonnelDTO.PersonSimpleDTO person = new TeamPersonnelDTO.PersonSimpleDTO();
            person.setUserId(captain.getCaptainId());
            person.setName(captain.getName());
            person.setRole("CAPTAIN");
            person.setPhone(captain.getPhone());
            personnel.add(person);
        });

        // 添加线路人员和路队长
        List<Route> routes = routeRepository.findByTeamId(teamId);
        for (Route route : routes) {
            // 添加路队长
            routeLeaderRepository.findByRouteId(route.getRouteId()).ifPresent(routeLeader -> {
                driverRepository.findById(routeLeader.getLeaderId()).ifPresent(leader -> {
                    TeamPersonnelDTO.PersonSimpleDTO person = new TeamPersonnelDTO.PersonSimpleDTO();
                    person.setUserId(leader.getDriverId());
                    person.setName(leader.getName());
                    person.setRole("ROUTE_LEADER");
                    person.setPhone(leader.getPhone());
                    personnel.add(person);
                });
            });

            // 添加司机
            List<Driver> drivers = driverRepository.findByRouteId(route.getRouteId());
            for (Driver driver : drivers) {
                // 跳过已经是路队长的司机
                if (routeLeaderRepository.existsByLeaderId(driver.getDriverId())) {
                    continue;
                }
                TeamPersonnelDTO.PersonSimpleDTO person = new TeamPersonnelDTO.PersonSimpleDTO();
                person.setUserId(driver.getDriverId());
                person.setName(driver.getName());
                person.setRole("DRIVER");
                person.setPhone(driver.getPhone());
                personnel.add(person);
            }
        }

        result.setPersonnel(personnel);
        return result;
    }

    @Override
    public RouteStationDTO getRouteStations(String routeId) {
        Route route = routeRepository.findById(routeId)
                .orElseThrow(() -> new IllegalArgumentException("线路不存在"));

        RouteStationDTO result = new RouteStationDTO();
        result.setRouteId(routeId);
        result.setRouteName(route.getRouteName());
        result.setOperateTime(route.getOperateTime());

        List<RouteStationDTO.StationSimpleDTO> stations = new ArrayList<>();
        List<RouteStation> routeStations = routeStationRepository.findByIdRouteIdOrderByStationOrder(routeId);

        for (RouteStation routeStation : routeStations) {
            Station station = stationRepository.findById(routeStation.getStationId()).orElse(null);
            if (station != null) {
                RouteStationDTO.StationSimpleDTO stationDTO = new RouteStationDTO.StationSimpleDTO();
                stationDTO.setStationOrder(routeStation.getStationOrder());
                stationDTO.setStationId(station.getStationId());
                stationDTO.setStationName(station.getStationName());
                stationDTO.setLocation(station.getLocation());
                stations.add(stationDTO);
            }
        }

        result.setStations(stations);
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getBasicProfile(String userId, String role) {
        String upperRole = role.toUpperCase();

        // 1. 司机 (DRIVER) 和 路队长 (ROUTE_LEADER) - 使用 DriverDetailView
        if ("DRIVER".equals(upperRole) || "ROUTE_LEADER".equals(upperRole)) {
            // 只需要查询 DriverDetailView 视图
            DriverDetailView view = driverDetailViewRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException("档案信息不存在。"));

            // 确保角色信息是正确的 (可选的安全检查)
            if ("ROUTE_LEADER".equals(upperRole) && (view.getIsRouteLeader() == null || !view.getIsRouteLeader())) {
                // 尽管数据结构相同，仍可抛出异常提示权限与数据不符
                throw new AccessDeniedException("用户是路队长，但档案数据未标记，请检查数据库。");
            }

            return (T) view; // 返回 DriverDetailView
        }

        // 2. 队长 (CAPTAIN) - 保持不变
        if ("CAPTAIN".equals(upperRole)) {
            // ... (保持之前构建 CaptainProfileDTO 的逻辑不变) ...
            Captain captain = captainRepository.findByCaptainId(userId)
                    .orElseThrow(() -> new IllegalArgumentException("队长信息不存在"));

            // 返回 CaptainProfileDTO
            return (T) buildCaptainProfileDTO(captain);
        }

        return null; // 默认返回
    }

    private CaptainProfileDTO buildCaptainProfileDTO(Captain captain) {
        // 假设您有 Team 实体和 TeamRepository，以及 Route 实体和 RouteRepository

        // 1. 查询 Team 信息
        Team team = teamRepository.findById(captain.getTeamId())
                .orElseThrow(() -> new IllegalArgumentException("车队信息不存在"));

        // 2. 查询该车队下的所有 Route 信息 (假设 RouteRepository 有 findByTeamId 方法)
        List<Route> routes = routeRepository.findByTeamId(captain.getTeamId());

        // 3. 组装 DTO
        CaptainProfileDTO dto = new CaptainProfileDTO();
        // 复制 Captain 实体属性
        BeanUtils.copyProperties(captain, dto);

        // 设置 Team 属性
        dto.setTeamName(team.getTeamName());

        // 设置路线列表
        List<RouteInfoDTO> routeInfos = routes.stream()
                .map(r -> {
                    RouteInfoDTO info = new RouteInfoDTO();
                    // 确保 Route 实体中有 getRouteNumber() 和 getName() 方法
                    info.setRouteNumber(r.getRouteNumber());
                    info.setRouteName(r.getRouteName());
                    return info;
                })
                .collect(Collectors.toList());
        dto.setRoutes(routeInfos);

        return dto;
    }
}