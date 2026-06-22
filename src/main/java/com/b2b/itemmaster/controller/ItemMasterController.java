package com.b2b.itemmaster.controller;

import com.b2b.itemmaster.dto.ExcelImportResultDto;
import com.b2b.itemmaster.dto.ItemCreateUpdateDto;
import com.b2b.itemmaster.dto.ItemResponseDto;
import com.b2b.itemmaster.service.ExcelImportService;
import com.b2b.itemmaster.service.ItemMasterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
@Tag(name = "Item Master API", description = "Endpoints for managing Products/Items, searching, filtering, and Excel importing")
public class ItemMasterController {

    private final ItemMasterService itemMasterService;
    private final ExcelImportService excelImportService;

    @PostMapping
    @Operation(summary = "Create a new Item (Product)")
    public ResponseEntity<ItemResponseDto> createItem(@Valid @RequestBody ItemCreateUpdateDto dto) {
        ItemResponseDto createdItem = itemMasterService.createItem(dto);
        return new ResponseEntity<>(createdItem, HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "List all Items with pagination")
    public ResponseEntity<Page<ItemResponseDto>> getAllItems(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("itemId").descending());
        Page<ItemResponseDto> items = itemMasterService.getAllItems(pageable);
        return ResponseEntity.ok(items);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an Item by ID")
    public ResponseEntity<ItemResponseDto> getItemById(@PathVariable Long id) {
        ItemResponseDto item = itemMasterService.getItemById(id);
        return ResponseEntity.ok(item);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing Item")
    public ResponseEntity<ItemResponseDto> updateItem(
            @PathVariable Long id,
            @Valid @RequestBody ItemCreateUpdateDto dto) {
        ItemResponseDto updatedItem = itemMasterService.updateItem(id, dto);
        return ResponseEntity.ok(updatedItem);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an Item")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id) {
        itemMasterService.deleteItem(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    @Operation(summary = "Search items by keyword (item code, name, or description) with pagination")
    public ResponseEntity<Page<ItemResponseDto>> searchItems(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("itemId").descending());
        Page<ItemResponseDto> items = itemMasterService.searchItems(keyword, pageable);
        return ResponseEntity.ok(items);
    }

    @GetMapping("/gst/{rate}")
    @Operation(summary = "Filter items by GST rate value with pagination")
    public ResponseEntity<Page<ItemResponseDto>> getItemsByGstRate(
            @PathVariable BigDecimal rate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("itemId").descending());
        Page<ItemResponseDto> items = itemMasterService.getItemsByGstRate(rate, pageable);
        return ResponseEntity.ok(items);
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Import items in bulk from an Excel file (.xls or .xlsx)")
    public ResponseEntity<ExcelImportResultDto> importItems(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty");
        }
        ExcelImportResultDto result = excelImportService.importItemsFromExcel(file);
        return ResponseEntity.ok(result);
    }
}
