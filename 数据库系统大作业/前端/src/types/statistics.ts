export interface TeamViolationStats {
  teamId: string;
  teamName: string;
  totalViolations: number;
  totalPenaltyPoints: number;
  violationTypeStats: Record<string, number>;
}