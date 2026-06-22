package com.b2b.itemmaster.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class GstDto {

    private Long gstId;

    @NotBlank(message = "HSN Code is required")
    @Size(max = 20, message = "HSN Code cannot exceed 20 characters")
    private String hsnCode;

    @NotNull(message = "GST Rate is required")
    @DecimalMin(value = "0.0", message = "GST Rate cannot be negative")
    private BigDecimal gstRate;
}
