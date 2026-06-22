package com.b2b.itemmaster.service;

import com.b2b.itemmaster.dto.GstDto;
import com.b2b.itemmaster.entity.GstMaster;
import com.b2b.itemmaster.exception.BusinessValidationException;
import com.b2b.itemmaster.exception.DuplicateResourceException;
import com.b2b.itemmaster.exception.ResourceNotFoundException;
import com.b2b.itemmaster.repository.GstMasterRepository;
import com.b2b.itemmaster.repository.ItemMasterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GstMasterService {

    private final GstMasterRepository gstMasterRepository;
    private final ItemMasterRepository itemMasterRepository;

    @Transactional
    public GstDto createGst(GstDto gstDto) {
        if (gstMasterRepository.existsByHsnCode(gstDto.getHsnCode())) {
            throw new DuplicateResourceException("GST record with HSN Code '" + gstDto.getHsnCode() + "' already exists.");
        }
        GstMaster gst = GstMaster.builder()
                .hsnCode(gstDto.getHsnCode())
                .gstRate(gstDto.getGstRate())
                .build();
        GstMaster savedGst = gstMasterRepository.save(gst);
        return convertToDto(savedGst);
    }

    @Transactional(readOnly = true)
    public List<GstDto> getAllGst() {
        return gstMasterRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public GstDto getGstById(Long id) {
        GstMaster gst = gstMasterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("GST record not found with ID: " + id));
        return convertToDto(gst);
    }

    @Transactional(readOnly = true)
    public GstDto getGstByHsnCode(String hsnCode) {
        GstMaster gst = gstMasterRepository.findByHsnCode(hsnCode)
                .orElseThrow(() -> new ResourceNotFoundException("GST record not found with HSN Code: " + hsnCode));
        return convertToDto(gst);
    }

    @Transactional
    public GstDto updateGst(Long id, GstDto gstDto) {
        GstMaster existingGst = gstMasterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("GST record not found with ID: " + id));

        if (gstMasterRepository.existsByHsnCodeAndGstIdNot(gstDto.getHsnCode(), id)) {
            throw new DuplicateResourceException("GST record with HSN Code '" + gstDto.getHsnCode() + "' already exists.");
        }

        existingGst.setHsnCode(gstDto.getHsnCode());
        existingGst.setGstRate(gstDto.getGstRate());
        GstMaster updatedGst = gstMasterRepository.save(existingGst);
        return convertToDto(updatedGst);
    }

    @Transactional
    public void deleteGst(Long id) {
        GstMaster gst = gstMasterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("GST record not found with ID: " + id));
        
        if (itemMasterRepository.existsByHsnCode(gst.getHsnCode())) {
            throw new BusinessValidationException("Cannot delete GST record with HSN Code '" + gst.getHsnCode() + "' because it is currently associated with one or more items.");
        }
        
        gstMasterRepository.delete(gst);
    }

    private GstDto convertToDto(GstMaster gst) {
        return GstDto.builder()
                .gstId(gst.getGstId())
                .hsnCode(gst.getHsnCode())
                .gstRate(gst.getGstRate())
                .build();
    }
}
