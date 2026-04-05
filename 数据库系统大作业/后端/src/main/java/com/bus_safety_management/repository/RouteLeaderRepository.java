// RouteLeaderRepository.java
package com.bus_safety_management.repository;

import com.bus_safety_management.pojo.RouteLeader;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface RouteLeaderRepository extends CrudRepository<RouteLeader, String> {
    Optional<RouteLeader> findByRouteId(String routeId);
    Optional<RouteLeader> findByLeaderId(String leaderId);
    boolean existsByLeaderId(String leaderId);

    boolean existsByRouteId(String routeId);
}