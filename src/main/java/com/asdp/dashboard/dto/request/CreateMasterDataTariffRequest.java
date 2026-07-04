package com.asdp.dashboard.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateMasterDataTariffRequest(
        @NotBlank String tariffType,
        @NotBlank String branchId,
        @NotBlank String portId,
        String dockId,
        String productType,
        String componentName,
        String waterType,
        @DecimalMin("0.00") BigDecimal tariffPerCall,
        @DecimalMin("0.00") BigDecimal kepilTariffPerCall,
        @DecimalMin("0.00") BigDecimal tariffPerTon,
        @NotNull LocalDate effectiveDate,
        Boolean active) {
}
