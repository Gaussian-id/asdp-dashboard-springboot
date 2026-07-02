package com.asdp.dashboard.controller;

import com.asdp.dashboard.dto.ApiResponse;
import com.asdp.dashboard.dto.ResolvedFilters;
import com.asdp.dashboard.dto.request.CreateServiceRequestRequest;
import com.asdp.dashboard.dto.response.CreateServiceRequestResponse;
import com.asdp.dashboard.dto.response.ServiceRequestResponse;
import com.asdp.dashboard.filter.AifAuthFilter;
import com.asdp.dashboard.interceptor.IdempotencyInterceptor;
import com.asdp.dashboard.service.DashboardReadService;
import com.asdp.dashboard.service.IdempotencyService;
import com.asdp.dashboard.service.ServiceRequestWriteService;
import com.asdp.dashboard.util.FilterParams;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * The one write endpoint in this POC. POST is the teaching centerpiece:
 * validated via jakarta.validation, made idempotent via
 * IdempotencyInterceptor + IdempotencyService, and persisted transactionally
 * via ServiceRequestWriteService.
 */
@RestController
@RequestMapping("/v1/dashboard/service-requests")
@Tag(name = "Dashboard - Service Requests")
public class ServiceRequestController {

    private final DashboardReadService readService;
    private final ServiceRequestWriteService writeService;
    private final IdempotencyService idempotencyService;
    private final ObjectMapper objectMapper;

    public ServiceRequestController(DashboardReadService readService,
                                     ServiceRequestWriteService writeService,
                                     IdempotencyService idempotencyService,
                                     ObjectMapper objectMapper) {
        this.readService = readService;
        this.writeService = writeService;
        this.idempotencyService = idempotencyService;
        this.objectMapper = objectMapper;
    }

    @GetMapping
    @Operation(summary = "Most recent service requests (orders) for the selected filter scope")
    public ApiResponse<List<ServiceRequestResponse>> list(
            @RequestParam(required = false) String portId,
            @RequestParam(required = false) String branchId,
            @RequestParam(required = false) String regionId,
            @RequestParam(required = false) String dateFrom,
            @RequestParam(required = false) String dateTo,
            @RequestParam(defaultValue = "5") int limit) {
        ResolvedFilters filters = FilterParams.resolve(portId, branchId, regionId, dateFrom, dateTo);
        return ApiResponse.success(readService.getLatestServiceRequests(filters, limit));
    }

    @PostMapping
    @Operation(
            summary = "Create a new service request",
            description = "Requires the AIF-Idempotency-Key header. Retrying with the same key "
                    + "and the same body replays the original response instead of creating a duplicate order.",
            parameters = @Parameter(name = "AIF-Idempotency-Key", in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER,
                    required = true, description = "Client-generated UUID, reused across retries of the same submission"))
    public ResponseEntity<ApiResponse<CreateServiceRequestResponse>> create(
            @Valid @RequestBody CreateServiceRequestRequest request,
            HttpServletRequest httpRequest) throws JsonProcessingException {

        CreateServiceRequestResponse created = writeService.createServiceRequest(request);
        ApiResponse<CreateServiceRequestResponse> body = ApiResponse.success(created);

        recordForIdempotency(httpRequest, body);

        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    private void recordForIdempotency(HttpServletRequest httpRequest, ApiResponse<CreateServiceRequestResponse> body)
            throws JsonProcessingException {
        String idempotencyKey = (String) httpRequest.getAttribute(IdempotencyInterceptor.IDEMPOTENCY_KEY_ATTRIBUTE);
        if (idempotencyKey == null) {
            // Defensive: IdempotencyInterceptor always sets this for POST before the
            // handler runs, unless it already short-circuited with a replay.
            return;
        }
        String clientId = (String) httpRequest.getAttribute(AifAuthFilter.CLIENT_ID_ATTRIBUTE);
        String requestHash = (String) httpRequest.getAttribute(IdempotencyInterceptor.REQUEST_HASH_ATTRIBUTE);
        idempotencyService.record(clientId, idempotencyKey, requestHash, HttpStatus.CREATED.value(),
                objectMapper.writeValueAsString(body));
    }
}
