package com.asdp.dashboard.controller;

import com.asdp.dashboard.dto.ApiResponse;
import com.asdp.dashboard.dto.ResolvedFilters;
import com.asdp.dashboard.dto.response.KpiServiceResponse;
import com.asdp.dashboard.exception.ApiException;
import com.asdp.dashboard.service.DashboardReadService;
import com.asdp.dashboard.util.FilterParams;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

@RestController
@RequestMapping("/v1/dashboard/kpi-service")
@Tag(name = "Dashboard reads")
public class KpiServiceController {

    // Same allow-list the Next.js route used to enforce in _shared.ts / kpi-service/route.ts.
    private static final Set<String> VALID_SERVICE_CODES = Set.of("BBM", "AIR", "SANDAR");

    private final DashboardReadService service;

    public KpiServiceController(DashboardReadService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "KPI aggregate for a single service type (BBM / AIR / SANDAR)")
    public ApiResponse<KpiServiceResponse> get(
            @RequestParam String serviceCode,
            @RequestParam(required = false) String portId,
            @RequestParam(required = false) String branchId,
            @RequestParam(required = false) String regionId,
            @RequestParam(required = false) String dateFrom,
            @RequestParam(required = false) String dateTo) {

        if (!VALID_SERVICE_CODES.contains(serviceCode)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR",
                    "serviceCode must be one of " + VALID_SERVICE_CODES);
        }

        ResolvedFilters filters = FilterParams.resolve(portId, branchId, regionId, dateFrom, dateTo);
        return ApiResponse.success(service.getKpiService(serviceCode, filters));
    }
}
