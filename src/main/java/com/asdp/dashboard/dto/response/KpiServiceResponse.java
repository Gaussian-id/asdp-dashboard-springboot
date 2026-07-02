package com.asdp.dashboard.dto.response;

/** Mirrors RpcKpiService in 00-front-end/src/types/erd/dashboard.ts */
public record KpiServiceResponse(
        String serviceCode,
        String serviceName,
        String unit,
        double totalProduksi,
        double totalPendapatan,
        double pendapatanTrend,
        long kapal) {
}
