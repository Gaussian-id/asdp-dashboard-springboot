package com.asdp.dashboard.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record MasterDataConfigurationResponse(
        List<LocationOption> branches,
        List<LocationOption> ports,
        List<LocationOption> docks,
        List<OperatorRecord> operators,
        List<TariffRecord> tariffs) {

    public record LocationOption(
            String id,
            String label,
            String parentId,
            String code,
            String type) {
    }

    public record OperatorRecord(
            String operatorId,
            String customerCode,
            String companyName,
            String npwp,
            String incentiveStatus,
            BigDecimal ppnRate,
            BigDecimal pphRate,
            String sktdNumber,
            boolean active) {
    }

    public record TariffRecord(
            String tariffId,
            String tariffType,
            String branchId,
            String branchName,
            String portId,
            String portName,
            String dockId,
            String dockName,
            String dockType,
            String serviceCode,
            String productType,
            String componentName,
            String waterType,
            BigDecimal tariffPerCall,
            BigDecimal kepilTariffPerCall,
            BigDecimal tariffPerTon,
            LocalDate effectiveDate,
            boolean active) {
    }
}
