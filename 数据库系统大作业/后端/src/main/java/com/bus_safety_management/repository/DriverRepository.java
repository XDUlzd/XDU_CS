// DriverRepository.java
package com.bus_safety_management.repository;

import com.bus_safety_management.pojo.Driver;
import com.bus_safety_management.pojo.RouteLeader;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface DriverRepository extends CrudRepository<Driver, String> {
    List<Driver> findByRouteId(String routeId);

    boolean existsByPhone(String phone);

    boolean existsByDriverIdAndRouteId(String driverId, String routeId);
}