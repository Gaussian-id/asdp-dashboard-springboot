package com.asdp.dashboard.dto.response;

/** Mirrors RpcRevenueSlice in 00-front-end/src/types/erd/dashboard.ts */
public record RevenueSliceResponse(String serviceCode, String serviceName, double total, double percentage) {
}
