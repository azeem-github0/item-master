package com.b2b.itemmaster.service;

import com.b2b.itemmaster.dto.ItemCreateUpdateDto;
import com.b2b.itemmaster.dto.ItemResponseDto;
import com.b2b.itemmaster.dto.UnitDto;
import com.b2b.itemmaster.entity.GstMaster;
import com.b2b.itemmaster.entity.ItemMaster;
import com.b2b.itemmaster.entity.UnitMaster;
import com.b2b.itemmaster.exception.BusinessValidationException;
import com.b2b.itemmaster.exception.DuplicateResourceException;
import com.b2b.itemmaster.exception.ResourceNotFoundException;
import com.b2b.itemmaster.repository.GstMasterRepository;
import com.b2b.itemmaster.repository.ItemMasterRepository;
import com.b2b.itemmaster.repository.UnitMasterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ItemMasterService {

    private final ItemMasterRepository itemMasterRepository;
    private final UnitMasterRepository unitMasterRepository;
    private final GstMasterRepository gstMasterRepository;

    @Transactional
    public ItemResponseDto createItem(ItemCreateUpdateDto dto) {
        validateBusinessRules(dto, null);

        UnitMaster unit = unitMasterRepository.findById(dto.getUnitId())
                .orElseThrow(() -> new ResourceNotFoundException("Unit not found with ID: " + dto.getUnitId()));

        GstMaster gst = gstMasterRepository.findByHsnCode(dto.getHsnCode())
                .orElseThrow(() -> new ResourceNotFoundException("HSN Code '" + dto.getHsnCode() + "' does not exist in GST Master."));

        ItemMaster item = ItemMaster.builder()
                .itemCode(dto.getItemCode())
                .itemName(dto.getItemName())
                .description(dto.getDescription())
                .unit(unit)
                .hsnCode(dto.getHsnCode())
                .gstRate(gst.getGstRate()) // Auto-fetch
                .purchasePrice(dto.getPurchasePrice())
                .sellingPrice(dto.getSellingPrice())
                .stockQty(dto.getStockQty())
                .status(dto.getStatus())
                .build();

        ItemMaster savedItem = itemMasterRepository.save(item);
        return convertToDto(savedItem);
    }

    @Transactional(readOnly = true)
    public ItemResponseDto getItemById(Long id) {
        ItemMaster item = itemMasterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with ID: " + id));
        return convertToDto(item);
    }

    @Transactional(readOnly = true)
    public Page<ItemResponseDto> getAllItems(Pageable pageable) {
        return itemMasterRepository.findAll(pageable)
                .map(this::convertToDto);
    }

    @Transactional
    public ItemResponseDto updateItem(Long id, ItemCreateUpdateDto dto) {
        ItemMaster existingItem = itemMasterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with ID: " + id));

        validateBusinessRules(dto, id);

        UnitMaster unit = unitMasterRepository.findById(dto.getUnitId())
                .orElseThrow(() -> new ResourceNotFoundException("Unit not found with ID: " + dto.getUnitId()));

        GstMaster gst = gstMasterRepository.findByHsnCode(dto.getHsnCode())
                .orElseThrow(() -> new ResourceNotFoundException("HSN Code '" + dto.getHsnCode() + "' does not exist in GST Master."));

        existingItem.setItemCode(dto.getItemCode());
        existingItem.setItemName(dto.getItemName());
        existingItem.setDescription(dto.getDescription());
        existingItem.setUnit(unit);
        existingItem.setHsnCode(dto.getHsnCode());
        existingItem.setGstRate(gst.getGstRate()); // Auto-fetch
        existingItem.setPurchasePrice(dto.getPurchasePrice());
        existingItem.setSellingPrice(dto.getSellingPrice());
        existingItem.setStockQty(dto.getStockQty());
        existingItem.setStatus(dto.getStatus());

        ItemMaster updatedItem = itemMasterRepository.save(existingItem);
        return convertToDto(updatedItem);
    }

    @Transactional
    public void deleteItem(Long id) {
        if (!itemMasterRepository.existsById(id)) {
            throw new ResourceNotFoundException("Item not found with ID: " + id);
        }
        itemMasterRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Page<ItemResponseDto> searchItems(String keyword, Pageable pageable) {
        return itemMasterRepository.findByItemCodeContainingIgnoreCaseOrItemNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                keyword, keyword, keyword, pageable)
                .map(this::convertToDto);
    }

    @Transactional(readOnly = true)
    public Page<ItemResponseDto> getItemsByGstRate(BigDecimal gstRate, Pageable pageable) {
        return itemMasterRepository.findByGstRate(gstRate, pageable)
                .map(this::convertToDto);
    }

    private void validateBusinessRules(ItemCreateUpdateDto dto, Long itemId) {
        // 1. Item Code must be unique
        if (itemId == null) {
            if (itemMasterRepository.existsByItemCode(dto.getItemCode())) {
                throw new DuplicateResourceException("Item Code '" + dto.getItemCode() + "' already exists.");
            }
        } else {
            if (itemMasterRepository.existsByItemCodeAndItemIdNot(dto.getItemCode(), itemId)) {
                throw new DuplicateResourceException("Item Code '" + dto.getItemCode() + "' already exists on another item.");
            }
        }

        // 2. Selling Price >= Purchase Price
        if (dto.getSellingPrice().compareTo(dto.getPurchasePrice()) < 0) {
            throw new BusinessValidationException("Selling Price (" + dto.getSellingPrice() 
                    + ") must be greater than or equal to Purchase Price (" + dto.getPurchasePrice() + ").");
        }

        // 3. Status must be ACTIVE or INACTIVE
        if (!"ACTIVE".equals(dto.getStatus()) && !"INACTIVE".equals(dto.getStatus())) {
            throw new BusinessValidationException("Status must be ACTIVE or INACTIVE.");
        }
    }

    public ItemResponseDto convertToDto(ItemMaster item) {
        UnitDto unitDto = item.getUnit() != null ? UnitDto.builder()
                .unitId(item.getUnit().getUnitId())
                .unitName(item.getUnit().getUnitName())
                .build() : null;

        return ItemResponseDto.builder()
                .itemId(item.getItemId())
                .itemCode(item.getItemCode())
                .itemName(item.getItemName())
                .description(item.getDescription())
                .unit(unitDto)
                .hsnCode(item.getHsnCode())
                .gstRate(item.getGstRate())
                .purchasePrice(item.getPurchasePrice())
                .sellingPrice(item.getSellingPrice())
                .stockQty(item.getStockQty())
                .status(item.getStatus())
                .createdDate(item.getCreatedDate())
                .build();
    }
}
