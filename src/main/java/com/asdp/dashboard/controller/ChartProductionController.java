package com.asdp.dashboard.controller;

import com.asdp.dashboard.dto.ApiResponse;
import com.asdp.dashboard.dto.ResolvedFilters;
import com.asdp.dashboard.dto.response.ProductionBarResponse;
import com.asdp.dashboard.service.DashboardReadService;
import com.asdp.dashboard.util.FilterParams;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/dashboard/chart-production")
@Tag(name = "Dashboard reads")
public class ChartProductionController {

    private final DashboardReadService service;

    public ChartProductionController(DashboardReadService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Production volume by service type (bar chart data)")
    public ApiResponse<List<ProductionBarResponse>> get(
            @RequestParam(required = false) String portId,
            @RequestParam(required = false) String branchId,
            @RequestParam(required = false) String regionId,
            @RequestParam(required = false) String dateFrom,
            @RequestParam(required = false) String dateTo) {
        ResolvedFilters filters = FilterParams.resolve(portId, branchId, regionId, dateFrom, dateTo);
        return ApiResponse.success(service.getChartProduction(filters));
    }
}
