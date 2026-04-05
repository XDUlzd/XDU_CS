// TeamRepository.java
package com.bus_safety_management.repository;

import com.bus_safety_management.pojo.Team;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TeamRepository extends CrudRepository<Team, String> {
    boolean existsByTeamName(String teamName);
}