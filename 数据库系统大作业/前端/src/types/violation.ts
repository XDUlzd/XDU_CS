export interface AddViolationRequest {
  driverId: string;
  plateNo: string;
  routeId: string;
  typeId: string;
  violationTime: string; // yyyy-MM-dd HH:mm:ss
  stationId?: string;
  description?: string;
}

export interface UpdateViolationStatusRequest {
  violationNumber: string;
  status: 'pending' | 'processed' | 'cancelled';
  remark?: string;
}

export interface DriverViolationQuery {
  startTime: string; // yyyy-MM-dd HH:mm:ss
  endTime: string; // yyyy-MM-dd HH:mm:ss
}

export interface DriverViolationRecord {
  violationNumber: string;
  violationTime: string;
  typeName: string;
  penaltyPoints: number;
  stationName?: string;
  status: string;
  description?: string;
}

export interface DriverAllViolations {
  driverId: string;
  driverName: string;
  totalViolations: number;
  totalPenaltyPoints: number;
  violations: DriverViolationRecord[];
}

export interface ViolationResponse {
  violationNumber: string;
  driverName: string;
  plateNo: string;
  routeName: string;
  typeName: string;
  penaltyPoints: number;
  violationTime: string;
  status: string;
}

export type DriverAllViolationsList = DriverAllViolations[];

export type ViolationResponseList = ViolationResponse[];