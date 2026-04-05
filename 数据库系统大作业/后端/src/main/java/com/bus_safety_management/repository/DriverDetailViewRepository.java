package com.bus_safety_management.repository;

import com.bus_safety_management.pojo.view.DriverDetailView;
import org.springframework.data.repository.CrudRepository;
import java.util.List;
import java.util.Optional;

public interface DriverDetailViewRepository extends CrudRepository<DriverDetailView, String> {
    List<DriverDetailView> findByTeamId(String teamId);

    List<DriverDetailView> findByRouteId(String routeId);
}
