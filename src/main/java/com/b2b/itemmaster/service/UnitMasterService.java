package com.b2b.itemmaster.service;

import com.b2b.itemmaster.dto.UnitDto;
import com.b2b.itemmaster.entity.UnitMaster;
import com.b2b.itemmaster.exception.BusinessValidationException;
import com.b2b.itemmaster.exception.DuplicateResourceException;
import com.b2b.itemmaster.exception.ResourceNotFoundException;
import com.b2b.itemmaster.repository.ItemMasterRepository;
import com.b2b.itemmaster.repository.UnitMasterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UnitMasterService {

    private final UnitMasterRepository unitMasterRepository;
    private final ItemMasterRepository itemMasterRepository;

    @Transactional
    public UnitDto createUnit(UnitDto unitDto) {
        if (unitMasterRepository.existsByUnitNameIgnoreCase(unitDto.getUnitName())) {
            throw new DuplicateResourceException("Unit with name '" + unitDto.getUnitName() + "' already exists.");
        }
        UnitMaster unit = UnitMaster.builder()
                .unitName(unitDto.getUnitName())
                .build();
        UnitMaster savedUnit = unitMasterRepository.save(unit);
        return convertToDto(savedUnit);
    }

    @Transactional(readOnly = true)
    public List<UnitDto> getAllUnits() {
        return unitMasterRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UnitDto getUnitById(Long id) {
        UnitMaster unit = unitMasterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Unit not found with ID: " + id));
        return convertToDto(unit);
    }

    @Transactional
    public UnitDto updateUnit(Long id, UnitDto unitDto) {
        UnitMaster existingUnit = unitMasterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Unit not found with ID: " + id));

        if (unitMasterRepository.existsByUnitNameIgnoreCaseAndUnitIdNot(unitDto.getUnitName(), id)) {
            throw new DuplicateResourceException("Unit with name '" + unitDto.getUnitName() + "' already exists.");
        }

        existingUnit.setUnitName(unitDto.getUnitName());
        UnitMaster updatedUnit = unitMasterRepository.save(existingUnit);
        return convertToDto(updatedUnit);
    }

    @Transactional
    public void deleteUnit(Long id) {
        if (!unitMasterRepository.existsById(id)) {
            throw new ResourceNotFoundException("Unit not found with ID: " + id);
        }
        if (itemMasterRepository.existsByUnitUnitId(id)) {
            throw new BusinessValidationException("Cannot delete unit with ID " + id + " because it is currently associated with one or more items.");
        }
        unitMasterRepository.deleteById(id);
    }

    private UnitDto convertToDto(UnitMaster unit) {
        return UnitDto.builder()
                .unitId(unit.getUnitId())
                .unitName(unit.getUnitName())
                .build();
    }
}
