import request from '@/utils/request';
import type { ApiResponse } from '@/types/api';
import type {
  AddViolationRequest,
  UpdateViolationStatusRequest,
  DriverViolationQuery,
  DriverAllViolations,
  DriverAllViolationsList,
  ViolationResponseList
} from '@/types/violation';

export const violationApi = {
  addViolation(data: AddViolationRequest): Promise<ApiResponse> {
    return request.post('/violation', data);
  },

  updateViolationStatus(data: UpdateViolationStatusRequest): Promise<ApiResponse> {
    return request.put('/violation/status', data);
  },

  getMyTeamViolations(): Promise<ApiResponse<DriverAllViolationsList>> {
    return request.get('/violation/my-team-records');
  },

  getMyRouteViolations(): Promise<ApiResponse<DriverAllViolationsList>> {
    return request.get('/violation/my-route-records');
  },

  getMyViolations(): Promise<ApiResponse<DriverAllViolations>> {
    return request.get('/violation/my-records');
  },

  getDriverViolationsByPeriod(driverId: string, params: DriverViolationQuery): Promise<ApiResponse<DriverAllViolations>> {
    return request.get(`/violation/driver/${driverId}/period`, { params });
  },

  getPendingDriverViolations(): Promise<ApiResponse<ViolationResponseList>> {
    return request.get(`/violation/record/pending`);
  },
};