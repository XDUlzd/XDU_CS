import request from '@/utils/request';
import type { ApiResponse } from '@/types/api';
import type { LoginRequest, LoginResponse, UpdatePersonalRequest, ResetPasswordRequest } from '@/types/auth';

export const authApi = {
  login(data: LoginRequest): Promise<ApiResponse<LoginResponse>> {
    return request.post('/auth/login', data);
  },

  updatePersonal(data: UpdatePersonalRequest): Promise<ApiResponse> {
    return request.put('/auth/personal', data);
  },

  resetPassword(data: ResetPasswordRequest): Promise<ApiResponse> {
    return request.put('/auth/password/reset', data);
  },
};