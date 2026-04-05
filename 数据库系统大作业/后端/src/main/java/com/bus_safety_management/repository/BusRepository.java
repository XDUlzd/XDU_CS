// BusRepository.java
package com.bus_safety_management.repository;

import com.bus_safety_management.pojo.Bus;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BusRepository extends CrudRepository<Bus, String> {
    List<Bus> findByRouteId(String routeId);
}