// RouteRepository.java  
package com.bus_safety_management.repository;

import com.bus_safety_management.pojo.Route;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RouteRepository extends CrudRepository<Route, String> {
    List<Route> findByTeamId(String teamId);
    boolean existsByRouteNumber(String routeNumber);
}