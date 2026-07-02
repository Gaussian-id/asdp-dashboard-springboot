package com.asdp.dashboard.dto.response;

/** Mirrors RpcServiceRequest in 00-front-end/src/types/erd/dashboard.ts */
public record ServiceRequestResponse(
        String serviceOrderId,
        String serviceOrderNo,
        String shipName,
        String status,
        String createdDate) {
}
