// ViolationTypeRepository.java
package com.bus_safety_management.repository;

import com.bus_safety_management.pojo.ViolationType;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ViolationTypeRepository extends CrudRepository<ViolationType, String> {
    boolean existsByTypeName(String typeName);
    // 添加批量查询方法

}