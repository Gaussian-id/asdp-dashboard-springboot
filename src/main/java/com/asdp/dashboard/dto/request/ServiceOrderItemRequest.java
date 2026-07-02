package com.asdp.dashboard.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record ServiceOrderItemRequest(
        @NotBlank(message = "serviceTypeId is required") String serviceTypeId,
        @NotNull(message = "quantityOrdered is required")
        @Positive(message = "quantityOrdered must be greater than zero") BigDecimal quantityOrdered,
        String unitOfMeasure) {
}
