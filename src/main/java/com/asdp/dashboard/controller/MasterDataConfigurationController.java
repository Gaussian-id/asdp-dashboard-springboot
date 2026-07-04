package com.asdp.dashboard.controller;

import com.asdp.dashboard.dto.ApiResponse;
import com.asdp.dashboard.dto.request.CreateMasterDataOperatorRequest;
import com.asdp.dashboard.dto.request.CreateMasterDataTariffRequest;
import com.asdp.dashboard.dto.response.MasterDataConfigurationResponse;
import com.asdp.dashboard.dto.response.MasterDataConfigurationResponse.OperatorRecord;
import com.asdp.dashboard.dto.response.MasterDataConfigurationResponse.TariffRecord;
import com.asdp.dashboard.filter.AifAuthFilter;
import com.asdp.dashboard.interceptor.IdempotencyInterceptor;
import com.asdp.dashboard.service.IdempotencyService;
import com.asdp.dashboard.service.MasterDataConfigurationService;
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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/master-data")
@Tag(name = "Master Data Configuration")
public class MasterDataConfigurationController {

    private final MasterDataConfigurationService service;
    private final IdempotencyService idempotencyService;
    private final ObjectMapper objectMapper;

    public MasterDataConfigurationController(MasterDataConfigurationService service,
                                             IdempotencyService idempotencyService,
                                             ObjectMapper objectMapper) {
        this.service = service;
        this.idempotencyService = idempotencyService;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/configuration")
    @Operation(summary = "Master data configuration lists for operator and tariff screens")
    public ApiResponse<MasterDataConfigurationResponse> configuration() {
        return ApiResponse.success(service.getConfiguration());
    }

    @PostMapping("/operators")
    @Operation(
            summary = "Create an operator master record",
            parameters = @Parameter(name = "AIF-Idempotency-Key",
                    in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER,
                    required = true,
                    description = "Client-generated UUID reused across retries of the same submission"))
    public ResponseEntity<ApiResponse<OperatorRecord>> createOperator(
            @Valid @RequestBody CreateMasterDataOperatorRequest request,
            HttpServletRequest httpRequest) throws JsonProcessingException {
        ApiResponse<OperatorRecord> body = ApiResponse.success(service.createOperator(request));
        recordForIdempotency(httpRequest, body);
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @PostMapping("/tariffs")
    @Operation(
            summary = "Create a Sandar, BBM, or Air Tawar tariff configuration",
            parameters = @Parameter(name = "AIF-Idempotency-Key",
                    in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER,
                    required = true,
                    description = "Client-generated UUID reused across retries of the same submission"))
    public ResponseEntity<ApiResponse<TariffRecord>> createTariff(
            @Valid @RequestBody CreateMasterDataTariffRequest request,
            HttpServletRequest httpRequest) throws JsonProcessingException {
        ApiResponse<TariffRecord> body = ApiResponse.success(service.createTariff(request));
        recordForIdempotency(httpRequest, body);
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    private void recordForIdempotency(HttpServletRequest httpRequest, ApiResponse<?> body)
            throws JsonProcessingException {
        String idempotencyKey = (String) httpRequest.getAttribute(IdempotencyInterceptor.IDEMPOTENCY_KEY_ATTRIBUTE);
        if (idempotencyKey == null) {
            return;
        }
        String clientId = (String) httpRequest.getAttribute(AifAuthFilter.CLIENT_ID_ATTRIBUTE);
        String requestHash = (String) httpRequest.getAttribute(IdempotencyInterceptor.REQUEST_HASH_ATTRIBUTE);
        idempotencyService.record(clientId, idempotencyKey, requestHash, HttpStatus.CREATED.value(),
                objectMapper.writeValueAsString(body));
    }
}
