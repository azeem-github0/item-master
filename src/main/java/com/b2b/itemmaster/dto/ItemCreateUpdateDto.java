package com.b2b.itemmaster.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemCreateUpdateDto {

    @NotBlank(message = "Item Code is required")
    @Size(max = 50, message = "Item Code cannot exceed 50 characters")
    private String itemCode;

    @NotBlank(message = "Item Name is required")
    @Size(max = 255, message = "Item Name cannot exceed 255 characters")
    private String itemName;

    private String description;

    @NotNull(message = "Unit ID is required")
    private Long unitId;

    @NotBlank(message = "HSN Code is required")
    @Size(max = 20, message = "HSN Code cannot exceed 20 characters")
    private String hsnCode;

    @NotNull(message = "Purchase Price is required")
    @DecimalMin(value = "0.0", message = "Purchase Price must be greater than or equal to 0")
    private BigDecimal purchasePrice;

    @NotNull(message = "Selling Price is required")
    @DecimalMin(value = "0.0", message = "Selling Price must be greater than or equal to 0")
    private BigDecimal sellingPrice;

    @NotNull(message = "Stock Quantity is required")
    @Min(value = 0, message = "Stock Quantity must be greater than or equal to 0")
    private Integer stockQty;

    @NotBlank(message = "Status is required")
    @Pattern(regexp = "^(ACTIVE|INACTIVE)$", message = "Status must be either ACTIVE or INACTIVE")
    private String status;
}
