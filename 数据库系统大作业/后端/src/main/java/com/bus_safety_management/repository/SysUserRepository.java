// SysUserRepository.java
package com.bus_safety_management.repository;

import com.bus_safety_management.pojo.SysUser;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface SysUserRepository extends CrudRepository<SysUser, String> {
    Optional<SysUser> findByUserIdAndPassword(String userId, String password);
}