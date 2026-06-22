package com.b2b.itemmaster.repository;

import com.b2b.itemmaster.entity.ItemMaster;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface ItemMasterRepository extends JpaRepository<ItemMaster, Long> {
    
    boolean existsByItemCode(String itemCode);
    
    boolean existsByItemCodeAndItemIdNot(String itemCode, Long itemId);
    
    Page<ItemMaster> findByItemCodeContainingIgnoreCaseOrItemNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            String itemCode, String itemName, String description, Pageable pageable);
            
    Page<ItemMaster> findByGstRate(BigDecimal gstRate, Pageable pageable);
    
    boolean existsByUnitUnitId(Long unitId);
    
    boolean existsByHsnCode(String hsnCode);
}
