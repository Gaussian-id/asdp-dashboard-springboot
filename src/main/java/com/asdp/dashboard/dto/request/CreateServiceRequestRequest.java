package com.asdp.dashboard.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CreateServiceRequestRequest(
        @NotBlank(message = "portId is required") String portId,
        String shipId,
        @NotEmpty(message = "at least one service item is required")
        @Valid List<ServiceOrderItemRequest> items) {
}
