package com.asdp.dashboard.dto.response;

/** Mirrors RpcProductionBar in 00-front-end/src/types/erd/dashboard.ts */
public record ProductionBarResponse(String serviceCode, String serviceName, double value, String unit) {
}
