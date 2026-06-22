package com.b2b.itemmaster.repository;

import com.b2b.itemmaster.entity.GstMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GstMasterRepository extends JpaRepository<GstMaster, Long> {
    Optional<GstMaster> findByHsnCode(String hsnCode);
    boolean existsByHsnCode(String hsnCode);
    boolean existsByHsnCodeAndGstIdNot(String hsnCode, Long gstId);
}
