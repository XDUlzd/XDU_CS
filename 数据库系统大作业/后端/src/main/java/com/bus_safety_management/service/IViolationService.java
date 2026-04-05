// IViolationService.java (仅修改方法签名)
package com.bus_safety_management.service;

import com.bus_safety_management.dto.violation.AddViolationRequestDTO;
import com.bus_safety_management.dto.violation.DriverAllViolationsDTO;
import com.bus_safety_management.dto.violation.UpdateViolationStatusDTO;
import com.bus_safety_management.dto.violation.ViolationResponseDTO;
import com.bus_safety_management.pojo.ViolationRecord;
import java.util.List;
import java.time.LocalDateTime;

public interface IViolationService {

    public void addViolation(AddViolationRequestDTO dto, String entryUserId, String entryUserRole);

    DriverAllViolationsDTO getDriverViolations(String driverId);

    ViolationRecord updateViolationStatus(UpdateViolationStatusDTO dto, String currentUserId, String currentUserRole);

    List<DriverAllViolationsDTO> getTeamViolations(String captainId);

    List<DriverAllViolationsDTO> getRouteViolations(String routeLeaderId);

    DriverAllViolationsDTO getDriverViolationsByPeriod(
            String targetDriverId,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String currentUserId,
            String currentUserRole
    );
    List<ViolationResponseDTO> getPendingDriverViolations(String currentUserId, String currentUserRole);
}