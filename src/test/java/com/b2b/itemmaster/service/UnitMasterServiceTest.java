package com.b2b.itemmaster.service;

import com.b2b.itemmaster.dto.UnitDto;
import com.b2b.itemmaster.entity.UnitMaster;
import com.b2b.itemmaster.exception.BusinessValidationException;
import com.b2b.itemmaster.exception.DuplicateResourceException;
import com.b2b.itemmaster.exception.ResourceNotFoundException;
import com.b2b.itemmaster.repository.ItemMasterRepository;
import com.b2b.itemmaster.repository.UnitMasterRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UnitMasterServiceTest {

    @Mock
    private UnitMasterRepository unitMasterRepository;

    @Mock
    private ItemMasterRepository itemMasterRepository;

    @InjectMocks
    private UnitMasterService unitMasterService;

    private UnitMaster unitKg;
    private UnitDto unitDtoKg;

    @BeforeEach
    void setUp() {
        unitKg = UnitMaster.builder().unitId(1L).unitName("Kg").build();
        unitDtoKg = UnitDto.builder().unitId(1L).unitName("Kg").build();
    }

    @Test
    void createUnit_Success() {
        when(unitMasterRepository.existsByUnitNameIgnoreCase("Kg")).thenReturn(false);
        when(unitMasterRepository.save(any(UnitMaster.class))).thenReturn(unitKg);

        UnitDto result = unitMasterService.createUnit(unitDtoKg);

        assertNotNull(result);
        assertEquals("Kg", result.getUnitName());
        verify(unitMasterRepository, times(1)).save(any(UnitMaster.class));
    }

    @Test
    void createUnit_Duplicate_ThrowsException() {
        when(unitMasterRepository.existsByUnitNameIgnoreCase("Kg")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> unitMasterService.createUnit(unitDtoKg));
        verify(unitMasterRepository, never()).save(any(UnitMaster.class));
    }

    @Test
    void getAllUnits_Success() {
        UnitMaster unitNos = UnitMaster.builder().unitId(2L).unitName("Nos").build();
        when(unitMasterRepository.findAll()).thenReturn(Arrays.asList(unitKg, unitNos));

        List<UnitDto> result = unitMasterService.getAllUnits();

        assertEquals(2, result.size());
        assertEquals("Kg", result.get(0).getUnitName());
        assertEquals("Nos", result.get(1).getUnitName());
    }

    @Test
    void getUnitById_Success() {
        when(unitMasterRepository.findById(1L)).thenReturn(Optional.of(unitKg));

        UnitDto result = unitMasterService.getUnitById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getUnitId());
        assertEquals("Kg", result.getUnitName());
    }

    @Test
    void getUnitById_NotFound_ThrowsException() {
        when(unitMasterRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> unitMasterService.getUnitById(99L));
    }

    @Test
    void updateUnit_Success() {
        UnitDto updateDto = UnitDto.builder().unitName("KiloGram").build();
        UnitMaster updatedUnit = UnitMaster.builder().unitId(1L).unitName("KiloGram").build();

        when(unitMasterRepository.findById(1L)).thenReturn(Optional.of(unitKg));
        when(unitMasterRepository.existsByUnitNameIgnoreCaseAndUnitIdNot("KiloGram", 1L)).thenReturn(false);
        when(unitMasterRepository.save(any(UnitMaster.class))).thenReturn(updatedUnit);

        UnitDto result = unitMasterService.updateUnit(1L, updateDto);

        assertNotNull(result);
        assertEquals("KiloGram", result.getUnitName());
    }

    @Test
    void deleteUnit_Success() {
        when(unitMasterRepository.existsById(1L)).thenReturn(true);
        when(itemMasterRepository.existsByUnitUnitId(1L)).thenReturn(false);

        assertDoesNotThrow(() -> unitMasterService.deleteUnit(1L));
        verify(unitMasterRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteUnit_InUse_ThrowsException() {
        when(unitMasterRepository.existsById(1L)).thenReturn(true);
        when(itemMasterRepository.existsByUnitUnitId(1L)).thenReturn(true);

        assertThrows(BusinessValidationException.class, () -> unitMasterService.deleteUnit(1L));
        verify(unitMasterRepository, never()).deleteById(1L);
    }
}
