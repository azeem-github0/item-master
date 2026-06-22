package com.b2b.itemmaster.service;

import com.b2b.itemmaster.dto.ItemCreateUpdateDto;
import com.b2b.itemmaster.dto.ItemResponseDto;
import com.b2b.itemmaster.entity.GstMaster;
import com.b2b.itemmaster.entity.ItemMaster;
import com.b2b.itemmaster.entity.UnitMaster;
import com.b2b.itemmaster.exception.BusinessValidationException;
import com.b2b.itemmaster.exception.DuplicateResourceException;
import com.b2b.itemmaster.exception.ResourceNotFoundException;
import com.b2b.itemmaster.repository.GstMasterRepository;
import com.b2b.itemmaster.repository.ItemMasterRepository;
import com.b2b.itemmaster.repository.UnitMasterRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ItemMasterServiceTest {

    @Mock
    private ItemMasterRepository itemMasterRepository;

    @Mock
    private UnitMasterRepository unitMasterRepository;

    @Mock
    private GstMasterRepository gstMasterRepository;

    @InjectMocks
    private ItemMasterService itemMasterService;

    private UnitMaster unitNos;
    private GstMaster gst18;
    private ItemCreateUpdateDto createDto;
    private ItemMaster savedItem;

    @BeforeEach
    void setUp() {
        unitNos = UnitMaster.builder().unitId(1L).unitName("Nos").build();
        gst18 = GstMaster.builder().gstId(1L).hsnCode("8471").gstRate(BigDecimal.valueOf(18.0)).build();
        
        createDto = ItemCreateUpdateDto.builder()
                .itemCode("ITM001")
                .itemName("Dell Laptop")
                .description("Core i5 Laptop")
                .unitId(1L)
                .hsnCode("8471")
                .purchasePrice(BigDecimal.valueOf(35000.0))
                .sellingPrice(BigDecimal.valueOf(42000.0))
                .stockQty(50)
                .status("ACTIVE")
                .build();

        savedItem = ItemMaster.builder()
                .itemId(1L)
                .itemCode("ITM001")
                .itemName("Dell Laptop")
                .description("Core i5 Laptop")
                .unit(unitNos)
                .hsnCode("8471")
                .gstRate(BigDecimal.valueOf(18.0))
                .purchasePrice(BigDecimal.valueOf(35000.0))
                .sellingPrice(BigDecimal.valueOf(42000.0))
                .stockQty(50)
                .status("ACTIVE")
                .build();
    }

    @Test
    void createItem_Success() {
        when(itemMasterRepository.existsByItemCode("ITM001")).thenReturn(false);
        when(unitMasterRepository.findById(1L)).thenReturn(Optional.of(unitNos));
        when(gstMasterRepository.findByHsnCode("8471")).thenReturn(Optional.of(gst18));
        when(itemMasterRepository.save(any(ItemMaster.class))).thenReturn(savedItem);

        ItemResponseDto result = itemMasterService.createItem(createDto);

        assertNotNull(result);
        assertEquals(1L, result.getItemId());
        assertEquals("ITM001", result.getItemCode());
        assertEquals(0, result.getGstRate().compareTo(BigDecimal.valueOf(18.0)));
        assertEquals("Nos", result.getUnit().getUnitName());
        verify(itemMasterRepository, times(1)).save(any(ItemMaster.class));
    }

    @Test
    void createItem_DuplicateItemCode_ThrowsException() {
        when(itemMasterRepository.existsByItemCode("ITM001")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> itemMasterService.createItem(createDto));
        verify(itemMasterRepository, never()).save(any(ItemMaster.class));
    }

    @Test
    void createItem_UnitNotFound_ThrowsException() {
        when(itemMasterRepository.existsByItemCode("ITM001")).thenReturn(false);
        when(unitMasterRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> itemMasterService.createItem(createDto));
    }

    @Test
    void createItem_HsnNotFound_ThrowsException() {
        when(itemMasterRepository.existsByItemCode("ITM001")).thenReturn(false);
        when(unitMasterRepository.findById(1L)).thenReturn(Optional.of(unitNos));
        when(gstMasterRepository.findByHsnCode("8471")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> itemMasterService.createItem(createDto));
    }

    @Test
    void createItem_SellingPriceLessThanPurchasePrice_ThrowsException() {
        createDto.setSellingPrice(BigDecimal.valueOf(30000.0)); // Less than purchase price (35000)

        assertThrows(BusinessValidationException.class, () -> itemMasterService.createItem(createDto));
    }

    @Test
    void createItem_InvalidStatus_ThrowsException() {
        createDto.setStatus("PENDING"); // Invalid status

        assertThrows(BusinessValidationException.class, () -> itemMasterService.createItem(createDto));
    }

    @Test
    void updateItem_Success() {
        ItemCreateUpdateDto updateDto = ItemCreateUpdateDto.builder()
                .itemCode("ITM001")
                .itemName("Dell Laptop Pro")
                .unitId(1L)
                .hsnCode("8471")
                .purchasePrice(BigDecimal.valueOf(40000.0))
                .sellingPrice(BigDecimal.valueOf(45000.0))
                .stockQty(30)
                .status("ACTIVE")
                .build();

        when(itemMasterRepository.findById(1L)).thenReturn(Optional.of(savedItem));
        when(itemMasterRepository.existsByItemCodeAndItemIdNot("ITM001", 1L)).thenReturn(false);
        when(unitMasterRepository.findById(1L)).thenReturn(Optional.of(unitNos));
        when(gstMasterRepository.findByHsnCode("8471")).thenReturn(Optional.of(gst18));
        
        ItemMaster updatedItem = savedItem;
        updatedItem.setItemName("Dell Laptop Pro");
        updatedItem.setPurchasePrice(BigDecimal.valueOf(40000.0));
        updatedItem.setSellingPrice(BigDecimal.valueOf(45000.0));
        updatedItem.setStockQty(30);
        
        when(itemMasterRepository.save(any(ItemMaster.class))).thenReturn(updatedItem);

        ItemResponseDto result = itemMasterService.updateItem(1L, updateDto);

        assertNotNull(result);
        assertEquals("Dell Laptop Pro", result.getItemName());
        assertEquals(0, result.getSellingPrice().compareTo(BigDecimal.valueOf(45000.0)));
    }
}
