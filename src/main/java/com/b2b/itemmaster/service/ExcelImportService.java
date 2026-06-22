package com.b2b.itemmaster.service;

import com.b2b.itemmaster.dto.ExcelImportResultDto;
import com.b2b.itemmaster.entity.GstMaster;
import com.b2b.itemmaster.entity.ItemMaster;
import com.b2b.itemmaster.entity.UnitMaster;
import com.b2b.itemmaster.repository.GstMasterRepository;
import com.b2b.itemmaster.repository.ItemMasterRepository;
import com.b2b.itemmaster.exception.BusinessValidationException;
import com.b2b.itemmaster.repository.UnitMasterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExcelImportService {

    private final ItemMasterRepository itemMasterRepository;
    private final UnitMasterRepository unitMasterRepository;
    private final GstMasterRepository gstMasterRepository;

    @Transactional
    public ExcelImportResultDto importItemsFromExcel(MultipartFile file) {
        ExcelImportResultDto result = new ExcelImportResultDto();
        List<ExcelImportResultDto.RowError> errors = new ArrayList<>();
        int successCount = 0;
        int failureCount = 0;
        int totalRows = 0;

        // Track item codes processed in the current sheet to prevent duplicate imports within the same file
        Set<String> processedItemCodesInSheet = new HashSet<>();

        try (InputStream is = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(is)) {

            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rowIterator = sheet.iterator();

            if (!rowIterator.hasNext()) {
                throw new IllegalArgumentException("The Excel sheet is empty");
            }

            // Parse header row
            Row headerRow = rowIterator.next();
            Map<String, Integer> headerMap = parseHeaders(headerRow);
            validateHeaders(headerMap);

            while (rowIterator.hasNext()) {
                Row row = rowIterator.next();
                
                // Skip completely empty rows
                if (isRowEmpty(row)) {
                    continue;
                }

                totalRows++;
                int currentRowNum = row.getRowNum() + 1; // 1-indexed for user display

                try {
                    // Extract fields using header mapping
                    String itemCode = getCleanStringValue(row.getCell(headerMap.get("Item Code")));
                    String itemName = getCleanStringValue(row.getCell(headerMap.get("Item Name")));
                    String unitName = getCleanStringValue(row.getCell(headerMap.get("Unit")));
                    String hsnCode = getCleanStringValue(row.getCell(headerMap.get("HSN Code")));
                    BigDecimal purchasePrice = getBigDecimalValue(row.getCell(headerMap.get("Purchase Price")));
                    BigDecimal sellingPrice = getBigDecimalValue(row.getCell(headerMap.get("Selling Price")));
                    Integer stockQty = getIntegerValue(row.getCell(headerMap.get("Stock Qty")));

                    List<String> rowErrors = new ArrayList<>();

                    // Validations
                    if (itemCode == null || itemCode.trim().isEmpty()) {
                        rowErrors.add("Item Code is required.");
                    }
                    if (itemName == null || itemName.trim().isEmpty()) {
                        rowErrors.add("Item Name is required.");
                    }
                    if (unitName == null || unitName.trim().isEmpty()) {
                        rowErrors.add("Unit is required.");
                    }
                    if (hsnCode == null || hsnCode.trim().isEmpty()) {
                        rowErrors.add("HSN Code is required.");
                    }
                    if (purchasePrice == null) {
                        rowErrors.add("Purchase Price is missing or invalid.");
                    } else if (purchasePrice.compareTo(BigDecimal.ZERO) < 0) {
                        rowErrors.add("Purchase Price cannot be negative.");
                    }
                    if (sellingPrice == null) {
                        rowErrors.add("Selling Price is missing or invalid.");
                    } else if (sellingPrice.compareTo(BigDecimal.ZERO) < 0) {
                        rowErrors.add("Selling Price cannot be negative.");
                    }
                    if (stockQty == null) {
                        rowErrors.add("Stock Qty is missing or invalid.");
                    } else if (stockQty < 0) {
                        rowErrors.add("Stock Qty cannot be negative.");
                    }

                    if (purchasePrice != null && sellingPrice != null && sellingPrice.compareTo(purchasePrice) < 0) {
                        rowErrors.add("Selling Price (" + sellingPrice + ") cannot be less than Purchase Price (" + purchasePrice + ").");
                    }

                    if (itemCode != null && !itemCode.trim().isEmpty()) {
                        String cleanItemCode = itemCode.trim();
                        if (processedItemCodesInSheet.contains(cleanItemCode)) {
                            rowErrors.add("Duplicate Item Code '" + cleanItemCode + "' found in this Excel sheet.");
                        } else if (itemMasterRepository.existsByItemCode(cleanItemCode)) {
                            rowErrors.add("Item Code '" + cleanItemCode + "' already exists in the database.");
                        }
                    }

                    // Lookups
                    UnitMaster unit = null;
                    if (unitName != null && !unitName.trim().isEmpty()) {
                        Optional<UnitMaster> unitOpt = unitMasterRepository.findByUnitNameIgnoreCase(unitName.trim());
                        if (unitOpt.isPresent()) {
                            unit = unitOpt.get();
                        } else {
                            rowErrors.add("Unit '" + unitName + "' does not exist in Unit Master.");
                        }
                    }

                    GstMaster gst = null;
                    if (hsnCode != null && !hsnCode.trim().isEmpty()) {
                        Optional<GstMaster> gstOpt = gstMasterRepository.findByHsnCode(hsnCode.trim());
                        if (gstOpt.isPresent()) {
                            gst = gstOpt.get();
                        } else {
                            rowErrors.add("HSN Code '" + hsnCode + "' does not exist in GST Master.");
                        }
                    }

                    if (!rowErrors.isEmpty()) {
                        String errorMessage = String.join(" | ", rowErrors);
                        errors.add(new ExcelImportResultDto.RowError(currentRowNum, errorMessage));
                        failureCount++;
                        continue;
                    }

                    // Save item
                    ItemMaster item = ItemMaster.builder()
                            .itemCode(itemCode.trim())
                            .itemName(itemName.trim())
                            .description("Imported from Excel")
                            .unit(unit)
                            .hsnCode(hsnCode.trim())
                            .gstRate(gst.getGstRate()) // Auto-fetch
                            .purchasePrice(purchasePrice)
                            .sellingPrice(sellingPrice)
                            .stockQty(stockQty)
                            .status("ACTIVE") // Default to ACTIVE on import
                            .build();

                    itemMasterRepository.save(item);
                    processedItemCodesInSheet.add(itemCode.trim());
                    successCount++;

                } catch (Exception ex) {
                    log.error("Error importing row {}", currentRowNum, ex);
                    errors.add(new ExcelImportResultDto.RowError(currentRowNum, "Unexpected error: " + ex.getMessage()));
                    failureCount++;
                }
            }

        } catch (Exception e) {
            log.error("Excel import failed", e);
            throw new BusinessValidationException("Failed to process Excel file: " + e.getMessage());
        }

        result.setTotalRows(totalRows);
        result.setSuccessCount(successCount);
        result.setFailureCount(failureCount);
        result.setErrors(errors);

        return result;
    }

    private Map<String, Integer> parseHeaders(Row headerRow) {
        Map<String, Integer> headerMap = new HashMap<>();
        for (Cell cell : headerRow) {
            String value = cell.getStringCellValue();
            if (value != null) {
                headerMap.put(value.trim(), cell.getColumnIndex());
            }
        }
        return headerMap;
    }

    private void validateHeaders(Map<String, Integer> headerMap) {
        String[] requiredHeaders = {
                "Item Code", "Item Name", "Unit", "HSN Code", "Purchase Price", "Selling Price", "Stock Qty"
        };
        List<String> missingHeaders = new ArrayList<>();
        for (String header : requiredHeaders) {
            if (!headerMap.containsKey(header)) {
                missingHeaders.add(header);
            }
        }
        if (!missingHeaders.isEmpty()) {
            throw new BusinessValidationException("Missing required Excel headers: " + String.join(", ", missingHeaders));
        }
    }

    private String getCleanStringValue(Cell cell) {
        if (cell == null) {
            return "";
        }
        if (cell.getCellType() == CellType.STRING) {
            return cell.getStringCellValue().trim();
        } else if (cell.getCellType() == CellType.NUMERIC) {
            double numericValue = cell.getNumericCellValue();
            // Handle integer represented as double (e.g. code like 8471.0)
            if (numericValue == (long) numericValue) {
                return String.valueOf((long) numericValue);
            }
            return String.valueOf(numericValue);
        } else if (cell.getCellType() == CellType.BOOLEAN) {
            return String.valueOf(cell.getBooleanCellValue());
        }
        return "";
    }

    private BigDecimal getBigDecimalValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        if (cell.getCellType() == CellType.NUMERIC) {
            return BigDecimal.valueOf(cell.getNumericCellValue());
        } else if (cell.getCellType() == CellType.STRING) {
            try {
                String val = cell.getStringCellValue().trim();
                return val.isEmpty() ? null : new BigDecimal(val);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    private Integer getIntegerValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        if (cell.getCellType() == CellType.NUMERIC) {
            return (int) cell.getNumericCellValue();
        } else if (cell.getCellType() == CellType.STRING) {
            try {
                String val = cell.getStringCellValue().trim();
                return val.isEmpty() ? null : Integer.parseInt(val);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    private boolean isRowEmpty(Row row) {
        if (row == null) {
            return true;
        }
        for (int c = row.getFirstCellNum(); c < row.getLastCellNum(); c++) {
            Cell cell = row.getCell(c);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                // If it contains non-blank data
                if (cell.getCellType() == CellType.STRING && cell.getStringCellValue().trim().isEmpty()) {
                    continue;
                }
                return false;
            }
        }
        return true;
    }
}
