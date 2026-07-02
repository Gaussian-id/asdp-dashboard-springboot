package com.asdp.dashboard.dto.response;

import java.util.List;

/** Mirrors RpcKpiSandar in 00-front-end/src/types/erd/dashboard.ts */
public record KpiSandarResponse(
        double totalProduksi,
        double totalPendapatan,
        double pendapatanTrend,
        long kapalBeroperasi,
        List<DermagaSlot> dermaga) {
}
