// 基础数据请求类型
export interface AddTeamRequest {
  teamId: string;
  teamName: string;
  contactPhone: string;
  address?: string;
}

export interface AddRouteRequest {
  routeId: string;
  routeName: string;
  routeNumber: string;
  operateTime: string;
  teamId: string;
}

export interface AddDriverRequest {
  driverId: string;
  name: string;
  gender: 'M' | 'F';
  hireDate: string;
  phone: string;
  routeId: string;
}

export interface AddBusRequest {
  plateNo: string;
  routeId: string;
  seatCount: number;
}

export interface AddStationRequest {
  stationId: string;
  stationName: string;
  location: string;
  stationStatus: 'active' | 'inactive';
}

export interface AddRouteStationRequest {
  routeId: string;
  stationId: string;
  stationOrder: number;
}

export interface AddCaptainRequest {
  captainId: string;
  teamId: string;
  name: string;
  gender: 'M' | 'F';
  phone: string;
  hireDate: string;
}

export interface AddRouteLeaderRequest {
  routeId: string;
  leaderId: string;
  appointmentDate: string;
}

// 基础数据响应类型
export interface TeamPersonnel {
  teamId: string;
  teamName: string;
  personnel: PersonSimple[];
}

export interface PersonSimple {
  userId: string;
  name: string;
  role: 'CAPTAIN' | 'ROUTE_LEADER' | 'DRIVER';
  phone?: string;
}

export interface RouteStation {
  routeId: string;
  routeName: string;
  operateTime: string;
  stations: StationSimple[];
}

export interface StationSimple {
  stationOrder: number;
  stationId: string;
  stationName: string;
  location: string;
}

export interface DriverDetail {
  driverId: string;
  name: string;
  gender: 'M' | 'F';
  hireDate: string;
  driverStatus: string;
  phone: string;
  routeId: string;
  routeName: string;
  routeNumber:string
  teamName: string;
  teamId: string;
  isRouteLeader: boolean;
}

export interface CaptainProfile {
  captainId: string;
  name: string;
  gender: string;
  phone: string;
  teamId: string;
  teamName: string;
  routes: RouteInfo[];
}

export interface RouteInfo {
  routeNumber: string;
  routeName: string;
}