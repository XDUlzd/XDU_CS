// StationRepository.java
package com.bus_safety_management.repository;

import com.bus_safety_management.pojo.Station;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StationRepository extends CrudRepository<Station, String> {
    boolean existsByStationName(String stationName);

}