package com.asdp.dashboard.controller;

import com.asdp.dashboard.dto.ApiResponse;
import com.asdp.dashboard.dto.response.FilterOptionsResponse;
import com.asdp.dashboard.service.DashboardReadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/dashboard/filter-options")
@Tag(name = "Dashboard reads")
public class FilterOptionsController {

    private final DashboardReadService service;

    public FilterOptionsController(DashboardReadService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Region / branch / port option lists for the filter dropdowns")
    public ApiResponse<FilterOptionsResponse> get() {
        return ApiResponse.success(service.getFilterOptions());
    }
}
