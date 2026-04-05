// CaptainRepository.java
package com.bus_safety_management.repository;

import com.bus_safety_management.pojo.Captain;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CaptainRepository extends CrudRepository<Captain, String> {
    Optional<Captain> findByTeamId(String teamId);
    boolean existsByTeamId(String teamId);

    @Query("SELECT c.teamId FROM Captain c WHERE c.captainId = :userId")
    Optional<String> findTeamIdByCaptainId(@Param("userId") String userId);

    Optional<Captain> findByCaptainId(String captainId);

}