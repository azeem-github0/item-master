package com.b2b.itemmaster.controller;

import com.b2b.itemmaster.dto.GstDto;
import com.b2b.itemmaster.service.GstMasterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/gst")
@RequiredArgsConstructor
@Tag(name = "GST Master API", description = "Endpoints for managing HSN Codes and GST rates")
public class GstMasterController {

    private final GstMasterService gstMasterService;

    @PostMapping
    @Operation(summary = "Add HSN Code and GST %")
    public ResponseEntity<GstDto> createGst(@Valid @RequestBody GstDto gstDto) {
        GstDto createdGst = gstMasterService.createGst(gstDto);
        return new ResponseEntity<>(createdGst, HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "List all GST records or search by HSN Code")
    public ResponseEntity<List<GstDto>> getAllGst(@RequestParam(required = false) String hsnCode) {
        if (hsnCode != null && !hsnCode.trim().isEmpty()) {
            try {
                GstDto gstDto = gstMasterService.getGstByHsnCode(hsnCode.trim());
                return ResponseEntity.ok(Collections.singletonList(gstDto));
            } catch (Exception e) {
                return ResponseEntity.ok(Collections.emptyList());
            }
        }
        List<GstDto> gstList = gstMasterService.getAllGst();
        return ResponseEntity.ok(gstList);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a GST record by ID")
    public ResponseEntity<GstDto> getGstById(@PathVariable Long id) {
        GstDto gstDto = gstMasterService.getGstById(id);
        return ResponseEntity.ok(gstDto);
    }

    @GetMapping("/hsn/{hsnCode}")
    @Operation(summary = "Search GST record by HSN Code")
    public ResponseEntity<GstDto> getGstByHsnCode(@PathVariable String hsnCode) {
        GstDto gstDto = gstMasterService.getGstByHsnCode(hsnCode);
        return ResponseEntity.ok(gstDto);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update GST % of an existing record")
    public ResponseEntity<GstDto> updateGst(@PathVariable Long id, @Valid @RequestBody GstDto gstDto) {
        GstDto updatedGst = gstMasterService.updateGst(id, gstDto);
        return ResponseEntity.ok(updatedGst);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a GST record")
    public ResponseEntity<Void> deleteGst(@PathVariable Long id) {
        gstMasterService.deleteGst(id);
        return ResponseEntity.noContent().build();
    }
}
