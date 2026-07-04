package com.asdp.dashboard.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record CreateMasterDataOperatorRequest(
        @NotBlank String customerCode,
        @NotBlank String companyName,
        String npwp,
        String incentiveStatus,
        @DecimalMin("0.00") BigDecimal ppnRate,
        @DecimalMin("0.00") BigDecimal pphRate,
        String sktdNumber,
        Boolean active) {
}
