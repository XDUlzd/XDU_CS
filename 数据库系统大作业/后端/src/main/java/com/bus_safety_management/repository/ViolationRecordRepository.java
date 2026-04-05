// ViolationRecordRepository.java
package com.bus_safety_management.repository;

import com.bus_safety_management.pojo.ViolationRecord;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ViolationRecordRepository extends CrudRepository<ViolationRecord, Long> {
    Optional<ViolationRecord> findByViolationNumber(String violationNumber);
    List<ViolationRecord> findByRouteId(String routeId);
    // 添加批量查询方法
    List<ViolationRecord> findByRouteIdIn(List<String> routeIds);
    List<ViolationRecord> findByDriverId(String driverId);
    List<ViolationRecord> findByDriverIdAndStatusNot(String driverId, String status);
    List<ViolationRecord> findByDriverIdAndViolationTimeBetweenAndStatusNot(
            String driverId,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String statusToExclude
    );
    List<ViolationRecord> findByRouteIdInAndViolationTimeBetween(
            List<String> routeIds,
            LocalDateTime startTime,
            LocalDateTime endTime
    );
    List<ViolationRecord> findByStatus(String status);
    List<ViolationRecord> findByDriverIdInAndStatus(List<String> driverIds, String status);
}