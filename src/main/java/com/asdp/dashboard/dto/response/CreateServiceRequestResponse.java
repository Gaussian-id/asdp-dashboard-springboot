package com.asdp.dashboard.dto.response;

public record CreateServiceRequestResponse(
        String serviceOrderId,
        String serviceOrderNo,
        String orderStatus,
        String createdDate) {
}
