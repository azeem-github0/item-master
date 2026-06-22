package com.b2b.itemmaster.repository;

import com.b2b.itemmaster.entity.UnitMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UnitMasterRepository extends JpaRepository<UnitMaster, Long> {
    Optional<UnitMaster> findByUnitNameIgnoreCase(String unitName);
    boolean existsByUnitNameIgnoreCase(String unitName);
    boolean existsByUnitNameIgnoreCaseAndUnitIdNot(String unitName, Long unitId);
}
