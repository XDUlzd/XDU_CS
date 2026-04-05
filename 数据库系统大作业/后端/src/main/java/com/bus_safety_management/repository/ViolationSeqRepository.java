// ViolationSeqRepository.java
package com.bus_safety_management.repository;

import com.bus_safety_management.pojo.ViolationSeq;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface ViolationSeqRepository extends CrudRepository<ViolationSeq, LocalDate> {
    Optional<ViolationSeq> findBySeqDate(LocalDate seqDate);
}