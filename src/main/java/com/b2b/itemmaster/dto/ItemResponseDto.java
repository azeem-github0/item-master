package com.b2b.itemmaster.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemResponseDto {

    private Long itemId;
    private String itemCode;
    private String itemName;
    private String description;
    private UnitDto unit;
    private String hsnCode;
    private BigDecimal gstRate;
    private BigDecimal purchasePrice;
    private BigDecimal sellingPrice;
    private Integer stockQty;
    private String status;
    private LocalDateTime createdDate;
}
