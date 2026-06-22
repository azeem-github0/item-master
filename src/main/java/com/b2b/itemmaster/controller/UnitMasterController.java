package com.b2b.itemmaster.controller;

import com.b2b.itemmaster.dto.UnitDto;
import com.b2b.itemmaster.service.UnitMasterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/units")
@RequiredArgsConstructor
@Tag(name = "Unit Master API", description = "Endpoints for managing Units of Measurement (UOM)")
public class UnitMasterController {

    private final UnitMasterService unitMasterService;

    @PostMapping
    @Operation(summary = "Create a new Unit")
    public ResponseEntity<UnitDto> createUnit(@Valid @RequestBody UnitDto unitDto) {
        UnitDto createdUnit = unitMasterService.createUnit(unitDto);
        return new ResponseEntity<>(createdUnit, HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "List all Units")
    public ResponseEntity<List<UnitDto>> getAllUnits() {
        List<UnitDto> units = unitMasterService.getAllUnits();
        return ResponseEntity.ok(units);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a Unit by ID")
    public ResponseEntity<UnitDto> getUnitById(@PathVariable Long id) {
        UnitDto unitDto = unitMasterService.getUnitById(id);
        return ResponseEntity.ok(unitDto);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing Unit UOM")
    public ResponseEntity<UnitDto> updateUnit(@PathVariable Long id, @Valid @RequestBody UnitDto unitDto) {
        UnitDto updatedUnit = unitMasterService.updateUnit(id, unitDto);
        return ResponseEntity.ok(updatedUnit);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a Unit UOM")
    public ResponseEntity<Void> deleteUnit(@PathVariable Long id) {
        unitMasterService.deleteUnit(id);
        return ResponseEntity.noContent().build();
    }
}
