export interface LoginRequest {
  userId: string;
  password: string;
}

export interface LoginResponse {
  userId: string;
  userName: string;
  role: 'ADMIN' | 'CAPTAIN' | 'ROUTE_LEADER' | 'DRIVER';
  token: string;
}

export interface UpdatePersonalRequest {
  oldPassword: string;
  newPassword: string;
}

export interface ResetPasswordRequest {
  targetUserId: string;
  newPassword: string;
}