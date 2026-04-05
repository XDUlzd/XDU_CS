import request from '@/utils/request';
import type { ApiResponse } from '@/types/api';
import type {
  AddTeamRequest,
  AddRouteRequest,
  AddDriverRequest,
  AddBusRequest,
  AddStationRequest,
  AddRouteStationRequest,
  AddCaptainRequest,
  AddRouteLeaderRequest,
  TeamPersonnel,
  RouteStation,
  DriverDetail,
  CaptainProfile,
} from '@/types/basic';

export const basicApi = {
  // 新增操作
  addTeam(data: AddTeamRequest): Promise<ApiResponse> {
    return request.post('/basic/team', data);
  },

  addRoute(data: AddRouteRequest): Promise<ApiResponse> {
    return request.post('/basic/route', data);
  },

  addDriver(data: AddDriverRequest): Promise<ApiResponse> {
    return request.post('/basic/driver', data);
  },

  addBus(data: AddBusRequest): Promise<ApiResponse> {
    return request.post('/basic/bus', data);
  },

  addStation(data: AddStationRequest): Promise<ApiResponse> {
    return request.post('/basic/station', data);
  },

  addRouteStation(data: AddRouteStationRequest): Promise<ApiResponse> {
    return request.post('/basic/route/station', data);
  },

  addCaptain(data: AddCaptainRequest): Promise<ApiResponse> {
    return request.post('/basic/captain', data);
  },

  addRouteLeader(data: AddRouteLeaderRequest): Promise<ApiResponse> {
    return request.post('/basic/routeleader', data);
  },

  // 查询操作
  getTeamPersonnel(teamId: string): Promise<ApiResponse<TeamPersonnel>> {
    return request.get(`/basic/team/${teamId}/personnel`);
  },

  getRouteStations(routeId: string): Promise<ApiResponse<RouteStation>> {
    return request.get(`/basic/route/${routeId}/stations`);
  },

  getDriverProfile(): Promise<ApiResponse<DriverDetail>> {
    return request.get('/basic/driver');
  },

  getRouteLeaderProfile(): Promise<ApiResponse<DriverDetail>> {
    return request.get('/basic/route-leader');
  },

  getCaptainProfile(): Promise<ApiResponse<CaptainProfile>> {
    return request.get('/basic/captain');
  },
};