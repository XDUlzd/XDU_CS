import request from '@/utils/request';
import type { ApiResponse } from '@/types/api';
import type { TeamViolationStats } from '@/types/statistics';

export const statisticsApi = {
  getTeamViolationStats(teamId: string, startTime: string, endTime: string): Promise<ApiResponse<TeamViolationStats>> {
    return request.get(`/stats/team/${teamId}`, {
      params: { startTime, endTime },
    });
  },
};