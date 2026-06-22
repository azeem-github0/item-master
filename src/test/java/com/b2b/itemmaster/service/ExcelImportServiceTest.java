package com.b2b.itemmaster.service;

import com.b2b.itemmaster.dto.ExcelImportResultDto;
import com.b2b.itemmaster.entity.GstMaster;
import com.b2b.itemmaster.entity.ItemMaster;
import com.b2b.itemmaster.entity.UnitMaster;
import com.b2b.itemmaster.repository.GstMasterRepository;
import com.b2b.itemmaster.repository.ItemMasterRepository;
import com.b2b.itemmaster.repository.UnitMasterRepository;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ExcelImportServiceTest {

    @Mock
    private ItemMasterRepository itemMasterRepository;

    @Mock
    private UnitMasterRepository unitMasterRepository;

    @Mock
    private GstMasterRepository gstMasterRepository;

    @InjectMocks
    private ExcelImportService excelImportService;

    private MockMultipartFile createExcelFile(String[][] data) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Items");
            for (int r = 0; r < data.length; r++) {
                Row row = sheet.createRow(r);
                for (int c = 0; c < data[r].length; c++) {
                    Cell cell = row.createCell(c);
                    cell.setCellValue(data[r][c]);
                }
            }
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            workbook.write(bos);
            return new MockMultipartFile("file", "items.xlsx",
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    bos.toByteArray());
        }
    }

    @Test
    void importItems_Success() throws IOException {
        String[][] data = {
                {"Item Code", "Item Name", "Unit", "HSN Code", "Purchase Price", "Selling Price", "Stock Qty"},
                {"ITM101", "Dell Monitor", "Nos", "8471", "8000", "9500", "20"}
        };
        MockMultipartFile file = createExcelFile(data);

        UnitMaster unitNos = UnitMaster.builder().unitId(1L).unitName("Nos").build();
        GstMaster gst18 = GstMaster.builder().gstId(1L).hsnCode("8471").gstRate(BigDecimal.valueOf(18.0)).build();

        when(unitMasterRepository.findByUnitNameIgnoreCase("Nos")).thenReturn(Optional.of(unitNos));
        when(gstMasterRepository.findByHsnCode("8471")).thenReturn(Optional.of(gst18));
        when(itemMasterRepository.existsByItemCode("ITM101")).thenReturn(false);
        when(itemMasterRepository.save(any(ItemMaster.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ExcelImportResultDto result = excelImportService.importItemsFromExcel(file);

        assertNotNull(result);
        assertEquals(1, result.getTotalRows());
        assertEquals(1, result.getSuccessCount());
        assertEquals(0, result.getFailureCount());
        assertTrue(result.getErrors().isEmpty());
        verify(itemMasterRepository, times(1)).save(any(ItemMaster.class));
    }

    @Test
    void importItems_ValidationFailures() throws IOException {
        String[][] data = {
                {"Item Code", "Item Name", "Unit", "HSN Code", "Purchase Price", "Selling Price", "Stock Qty"},
                {"ITM101", "Dell Monitor", "Nos", "8471", "8000", "7500", "20"}, // Error: Selling < Purchase
                {"ITM102", "Basmati Rice", "Kg", "9999", "100", "120", "50"}       // Error: HSN does not exist
        };
        MockMultipartFile file = createExcelFile(data);

        UnitMaster unitNos = UnitMaster.builder().unitId(1L).unitName("Nos").build();
        UnitMaster unitKg = UnitMaster.builder().unitId(2L).unitName("Kg").build();
        GstMaster gst18 = GstMaster.builder().gstId(1L).hsnCode("8471").gstRate(BigDecimal.valueOf(18.0)).build();

        when(unitMasterRepository.findByUnitNameIgnoreCase("Nos")).thenReturn(Optional.of(unitNos));
        when(unitMasterRepository.findByUnitNameIgnoreCase("Kg")).thenReturn(Optional.of(unitKg));
        when(gstMasterRepository.findByHsnCode("8471")).thenReturn(Optional.of(gst18));
        when(gstMasterRepository.findByHsnCode("9999")).thenReturn(Optional.empty()); // HSN not found
        
        when(itemMasterRepository.existsByItemCode("ITM101")).thenReturn(false);
        when(itemMasterRepository.existsByItemCode("ITM102")).thenReturn(false);

        ExcelImportResultDto result = excelImportService.importItemsFromExcel(file);

        assertNotNull(result);
        assertEquals(2, result.getTotalRows());
        assertEquals(0, result.getSuccessCount());
        assertEquals(2, result.getFailureCount());
        assertEquals(2, result.getErrors().size());
        
        assertTrue(result.getErrors().get(0).getErrorMessage().contains("Selling Price"));
        assertTrue(result.getErrors().get(0).getErrorMessage().contains("cannot be less than Purchase Price"));
        assertTrue(result.getErrors().get(1).getErrorMessage().contains("HSN Code '9999' does not exist in GST Master"));
        verify(itemMasterRepository, never()).save(any(ItemMaster.class));
    }
}
