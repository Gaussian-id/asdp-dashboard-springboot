package com.asdp.dashboard.dto;

import java.time.LocalDate;

/**
 * Mirrors ResolvedFilters in the Next.js codebase
 * (00-front-end/src/providers/IDashboardProvider.ts) - null means "no filter".
 */
public record ResolvedFilters(
        String portId,
        String branchId,
        String regionId,
        LocalDate dateFrom,
        LocalDate dateTo) {
}
