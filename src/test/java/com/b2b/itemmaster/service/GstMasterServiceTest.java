package com.b2b.itemmaster.service;

import com.b2b.itemmaster.dto.GstDto;
import com.b2b.itemmaster.entity.GstMaster;
import com.b2b.itemmaster.exception.BusinessValidationException;
import com.b2b.itemmaster.exception.DuplicateResourceException;
import com.b2b.itemmaster.exception.ResourceNotFoundException;
import com.b2b.itemmaster.repository.GstMasterRepository;
import com.b2b.itemmaster.repository.ItemMasterRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class GstMasterServiceTest {

    @Mock
    private GstMasterRepository gstMasterRepository;

    @Mock
    private ItemMasterRepository itemMasterRepository;

    @InjectMocks
    private GstMasterService gstMasterService;

    private GstMaster gstActive;
    private GstDto gstDtoActive;

    @BeforeEach
    void setUp() {
        gstActive = GstMaster.builder().gstId(1L).hsnCode("8471").gstRate(BigDecimal.valueOf(18.0)).build();
        gstDtoActive = GstDto.builder().gstId(1L).hsnCode("8471").gstRate(BigDecimal.valueOf(18.0)).build();
    }

    @Test
    void createGst_Success() {
        when(gstMasterRepository.existsByHsnCode("8471")).thenReturn(false);
        when(gstMasterRepository.save(any(GstMaster.class))).thenReturn(gstActive);

        GstDto result = gstMasterService.createGst(gstDtoActive);

        assertNotNull(result);
        assertEquals("8471", result.getHsnCode());
        assertEquals(0, result.getGstRate().compareTo(BigDecimal.valueOf(18.0)));
        verify(gstMasterRepository, times(1)).save(any(GstMaster.class));
    }

    @Test
    void createGst_DuplicateHsn_ThrowsException() {
        when(gstMasterRepository.existsByHsnCode("8471")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> gstMasterService.createGst(gstDtoActive));
        verify(gstMasterRepository, never()).save(any(GstMaster.class));
    }

    @Test
    void getAllGst_Success() {
        GstMaster gstZero = GstMaster.builder().gstId(2L).hsnCode("1001").gstRate(BigDecimal.ZERO).build();
        when(gstMasterRepository.findAll()).thenReturn(Arrays.asList(gstActive, gstZero));

        List<GstDto> result = gstMasterService.getAllGst();

        assertEquals(2, result.size());
        assertEquals("8471", result.get(0).getHsnCode());
        assertEquals("1001", result.get(1).getHsnCode());
    }

    @Test
    void getGstById_Success() {
        when(gstMasterRepository.findById(1L)).thenReturn(Optional.of(gstActive));

        GstDto result = gstMasterService.getGstById(1L);

        assertNotNull(result);
        assertEquals("8471", result.getHsnCode());
    }

    @Test
    void getGstByHsnCode_Success() {
        when(gstMasterRepository.findByHsnCode("8471")).thenReturn(Optional.of(gstActive));

        GstDto result = gstMasterService.getGstByHsnCode("8471");

        assertNotNull(result);
        assertEquals(1L, result.getGstId());
        assertEquals("8471", result.getHsnCode());
    }

    @Test
    void getGstByHsnCode_NotFound_ThrowsException() {
        when(gstMasterRepository.findByHsnCode("9999")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> gstMasterService.getGstByHsnCode("9999"));
    }

    @Test
    void updateGst_Success() {
        GstDto updateDto = GstDto.builder().hsnCode("8471").gstRate(BigDecimal.valueOf(12.0)).build();
        GstMaster updatedGst = GstMaster.builder().gstId(1L).hsnCode("8471").gstRate(BigDecimal.valueOf(12.0)).build();

        when(gstMasterRepository.findById(1L)).thenReturn(Optional.of(gstActive));
        when(gstMasterRepository.existsByHsnCodeAndGstIdNot("8471", 1L)).thenReturn(false);
        when(gstMasterRepository.save(any(GstMaster.class))).thenReturn(updatedGst);

        GstDto result = gstMasterService.updateGst(1L, updateDto);

        assertNotNull(result);
        assertEquals(0, result.getGstRate().compareTo(BigDecimal.valueOf(12.0)));
    }

    @Test
    void deleteGst_Success() {
        when(gstMasterRepository.findById(1L)).thenReturn(Optional.of(gstActive));
        when(itemMasterRepository.existsByHsnCode("8471")).thenReturn(false);

        assertDoesNotThrow(() -> gstMasterService.deleteGst(1L));
        verify(gstMasterRepository, times(1)).delete(gstActive);
    }

    @Test
    void deleteGst_InUse_ThrowsException() {
        when(gstMasterRepository.findById(1L)).thenReturn(Optional.of(gstActive));
        when(itemMasterRepository.existsByHsnCode("8471")).thenReturn(true);

        assertThrows(BusinessValidationException.class, () -> gstMasterService.deleteGst(1L));
        verify(gstMasterRepository, never()).delete(any(GstMaster.class));
    }
}
