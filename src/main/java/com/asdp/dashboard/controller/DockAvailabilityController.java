package com.asdp.dashboard.controller;

import com.asdp.dashboard.dto.ApiResponse;
import com.asdp.dashboard.dto.ResolvedFilters;
import com.asdp.dashboard.dto.response.DockAvailabilityResponse;
import com.asdp.dashboard.service.DashboardReadService;
import com.asdp.dashboard.util.FilterParams;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/dashboard/dock-availability")
@Tag(name = "Dashboard reads")
public class DockAvailabilityController {

    private final DashboardReadService service;

    public DockAvailabilityController(DashboardReadService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Dock/terminal occupancy for the selected port scope")
    public ApiResponse<DockAvailabilityResponse> get(
            @RequestParam(required = false) String portId,
            @RequestParam(required = false) String branchId,
            @RequestParam(required = false) String regionId) {
        ResolvedFilters filters = FilterParams.resolve(portId, branchId, regionId, null, null);
        return ApiResponse.success(service.getDockAvailability(filters));
    }
}
