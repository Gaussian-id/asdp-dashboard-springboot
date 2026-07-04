package com.asdp.dashboard.service;

import com.asdp.dashboard.dto.request.CreateMasterDataOperatorRequest;
import com.asdp.dashboard.dto.request.CreateMasterDataTariffRequest;
import com.asdp.dashboard.dto.response.MasterDataConfigurationResponse;
import com.asdp.dashboard.dto.response.MasterDataConfigurationResponse.OperatorRecord;
import com.asdp.dashboard.dto.response.MasterDataConfigurationResponse.TariffRecord;
import com.asdp.dashboard.exception.ApiException;
import com.asdp.dashboard.exception.ResourceNotFoundException;
import com.asdp.dashboard.repository.MasterDataConfigurationRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class MasterDataConfigurationService {

    private final MasterDataConfigurationRepository repository;

    public MasterDataConfigurationService(MasterDataConfigurationRepository repository) {
        this.repository = repository;
    }

    public MasterDataConfigurationResponse getConfiguration() {
        return repository.getConfiguration();
    }

    @Transactional
    public OperatorRecord createOperator(CreateMasterDataOperatorRequest request) {
        try {
            return repository.insertOperator(UUID.randomUUID().toString(), request);
        } catch (DataIntegrityViolationException ex) {
            throw new ApiException(HttpStatus.CONFLICT, "DUPLICATE_OPERATOR",
                    "Operator customer code already exists");
        }
    }

    @Transactional
    public TariffRecord createTariff(CreateMasterDataTariffRequest request) {
        String tariffType = normalizeTariffType(request.tariffType());
        validateTariffPayload(tariffType, request);

        try {
            String serviceTypeId = repository.serviceTypeIdFor(serviceCodeFor(tariffType));
            String dockType = repository.dockTypeFor(request.dockId());
            return repository.insertTariff(UUID.randomUUID().toString(), tariffType, serviceTypeId, dockType, request);
        } catch (EmptyResultDataAccessException ex) {
            throw new ResourceNotFoundException("Referenced master data was not found");
        } catch (DataIntegrityViolationException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REFERENCE",
                    "Tariff references an invalid branch, port, dock, or service type");
        }
    }

    private String normalizeTariffType(String value) {
        String type = value == null ? "" : value.trim().toUpperCase();
        if (!type.equals("SANDAR") && !type.equals("BBM") && !type.equals("AIR")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR",
                    "tariffType must be SANDAR, BBM, or AIR");
        }
        return type;
    }

    private void validateTariffPayload(String tariffType, CreateMasterDataTariffRequest request) {
        if (tariffType.equals("SANDAR")) {
            require(hasText(request.dockId()), "dockId is required for Sandar tariffs");
            require(request.tariffPerCall() != null, "tariffPerCall is required for Sandar tariffs");
        }
        if (tariffType.equals("BBM")) {
            require(hasText(request.dockId()), "dockId is required for BBM tariff placeholders");
            require(request.tariffPerTon() != null, "tariffPerTon is required for BBM tariff placeholders");
        }
        if (tariffType.equals("AIR")) {
            require(request.tariffPerTon() != null, "tariffPerTon is required for Air Tawar tariff placeholders");
        }
    }

    private String serviceCodeFor(String tariffType) {
        return switch (tariffType) {
            case "SANDAR" -> "SANDAR";
            case "BBM" -> "BBM";
            case "AIR" -> "AIR";
            default -> throw new IllegalArgumentException("Unexpected tariff type " + tariffType);
        };
    }

    private void require(boolean valid, String message) {
        if (!valid) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", message);
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
