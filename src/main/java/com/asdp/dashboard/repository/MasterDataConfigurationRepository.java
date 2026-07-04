package com.asdp.dashboard.repository;

import com.asdp.dashboard.dto.request.CreateMasterDataOperatorRequest;
import com.asdp.dashboard.dto.request.CreateMasterDataTariffRequest;
import com.asdp.dashboard.dto.response.MasterDataConfigurationResponse;
import com.asdp.dashboard.dto.response.MasterDataConfigurationResponse.LocationOption;
import com.asdp.dashboard.dto.response.MasterDataConfigurationResponse.OperatorRecord;
import com.asdp.dashboard.dto.response.MasterDataConfigurationResponse.TariffRecord;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;

@Repository
public class MasterDataConfigurationRepository {

    private final JdbcTemplate jdbcTemplate;

    public MasterDataConfigurationRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public MasterDataConfigurationResponse getConfiguration() {
        return new MasterDataConfigurationResponse(
                getBranches(),
                getPorts(),
                getDocks(),
                getOperators(),
                getTariffs());
    }

    public OperatorRecord insertOperator(String operatorId, CreateMasterDataOperatorRequest request) {
        jdbcTemplate.update("""
                INSERT INTO M_OPERATOR (
                  OPERATOR_ID, CUSTOMER_CODE, COMPANY_NAME, NPWP, INCENTIVE_STATUS,
                  PPN_RATE, PPH_RATE, SKTD_NUMBER, IS_ACTIVE
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                operatorId,
                clean(request.customerCode()),
                clean(request.companyName()),
                clean(request.npwp()),
                defaultString(request.incentiveStatus(), "NON_INSENTIF"),
                defaultNumber(request.ppnRate(), new BigDecimal("12")),
                defaultNumber(request.pphRate(), new BigDecimal("2")),
                clean(request.sktdNumber()),
                boolNumber(request.active(), true));
        return findOperator(operatorId);
    }

    public TariffRecord insertTariff(String tariffId,
                                     String tariffType,
                                     String serviceTypeId,
                                     String dockType,
                                     CreateMasterDataTariffRequest request) {
        jdbcTemplate.update("""
                INSERT INTO M_SERVICE_TARIFF (
                  TARIFF_ID, TARIFF_TYPE, BRANCH_ID, PORT_ID, DOCK_ID, SERVICE_TYPE_ID,
                  DOCK_TYPE, PRODUCT_TYPE, COMPONENT_NAME, WATER_TYPE,
                  TARIFF_PER_CALL, KEPIL_TARIFF_PER_CALL, TARIFF_PER_TON,
                  UNIT_OF_MEASURE, EFFECTIVE_DATE, IS_ACTIVE
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                tariffId,
                tariffType,
                request.branchId(),
                request.portId(),
                clean(request.dockId()),
                serviceTypeId,
                dockType,
                clean(request.productType()),
                clean(request.componentName()),
                clean(request.waterType()),
                request.tariffPerCall(),
                defaultNumber(request.kepilTariffPerCall(), BigDecimal.ZERO),
                request.tariffPerTon(),
                unitFor(tariffType),
                Date.valueOf(request.effectiveDate()),
                boolNumber(request.active(), true));
        return findTariff(tariffId);
    }

    public String serviceTypeIdFor(String serviceCode) {
        return jdbcTemplate.queryForObject("""
                SELECT SERVICE_TYPE_ID
                  FROM M_SERVICE_TYPE
                 WHERE SERVICE_CODE = ?
                   AND NVL(IS_ACTIVE, 1) = 1
                """, String.class, serviceCode);
    }

    public String dockTypeFor(String dockId) {
        if (dockId == null || dockId.isBlank()) {
            return null;
        }
        return jdbcTemplate.queryForObject("""
                SELECT DOCK_TYPE
                  FROM M_DOCK
                 WHERE DOCK_ID = ?
                   AND NVL(IS_ACTIVE, 1) = 1
                """, String.class, dockId);
    }

    private List<LocationOption> getBranches() {
        return jdbcTemplate.query("""
                SELECT BRANCH_ID, BRANCH_NAME, REGION_ID, BRANCH_CODE
                  FROM M_BRANCH
                 WHERE NVL(IS_ACTIVE, 1) = 1
                 ORDER BY BRANCH_NAME
                """, (rs, rowNum) -> new LocationOption(
                rs.getString("BRANCH_ID"),
                rs.getString("BRANCH_NAME"),
                rs.getString("REGION_ID"),
                rs.getString("BRANCH_CODE"),
                null));
    }

    private List<LocationOption> getPorts() {
        return jdbcTemplate.query("""
                SELECT PORT_ID, PORT_NAME, BRANCH_ID, PORT_CODE
                  FROM M_PORT
                 WHERE NVL(IS_ACTIVE, 1) = 1
                 ORDER BY PORT_NAME
                """, (rs, rowNum) -> new LocationOption(
                rs.getString("PORT_ID"),
                rs.getString("PORT_NAME"),
                rs.getString("BRANCH_ID"),
                rs.getString("PORT_CODE"),
                null));
    }

    private List<LocationOption> getDocks() {
        return jdbcTemplate.query("""
                SELECT DOCK_ID, DOCK_NAME, PORT_ID, DOCK_CODE, DOCK_TYPE
                  FROM M_DOCK
                 WHERE NVL(IS_ACTIVE, 1) = 1
                 ORDER BY DOCK_NAME
                """, (rs, rowNum) -> new LocationOption(
                rs.getString("DOCK_ID"),
                rs.getString("DOCK_NAME"),
                rs.getString("PORT_ID"),
                rs.getString("DOCK_CODE"),
                rs.getString("DOCK_TYPE")));
    }

    private List<OperatorRecord> getOperators() {
        return jdbcTemplate.query("""
                SELECT OPERATOR_ID, CUSTOMER_CODE, COMPANY_NAME, NPWP, INCENTIVE_STATUS,
                       PPN_RATE, PPH_RATE, SKTD_NUMBER, NVL(IS_ACTIVE, 1) AS IS_ACTIVE
                  FROM M_OPERATOR
                 ORDER BY COMPANY_NAME
                """, (rs, rowNum) -> mapOperator(rs));
    }

    private List<TariffRecord> getTariffs() {
        return jdbcTemplate.query(tariffSql() + " ORDER BY t.TARIFF_TYPE, b.BRANCH_NAME, p.PORT_NAME, d.DOCK_NAME",
                (rs, rowNum) -> mapTariff(rs));
    }

    private OperatorRecord findOperator(String operatorId) {
        return jdbcTemplate.queryForObject("""
                SELECT OPERATOR_ID, CUSTOMER_CODE, COMPANY_NAME, NPWP, INCENTIVE_STATUS,
                       PPN_RATE, PPH_RATE, SKTD_NUMBER, NVL(IS_ACTIVE, 1) AS IS_ACTIVE
                  FROM M_OPERATOR
                 WHERE OPERATOR_ID = ?
                """, (rs, rowNum) -> mapOperator(rs), operatorId);
    }

    private TariffRecord findTariff(String tariffId) {
        return jdbcTemplate.queryForObject(tariffSql() + " WHERE t.TARIFF_ID = ?",
                (rs, rowNum) -> mapTariff(rs), tariffId);
    }

    private String tariffSql() {
        return """
                SELECT t.TARIFF_ID, t.TARIFF_TYPE, t.BRANCH_ID, b.BRANCH_NAME,
                       t.PORT_ID, p.PORT_NAME, t.DOCK_ID, d.DOCK_NAME,
                       NVL(t.DOCK_TYPE, d.DOCK_TYPE) AS DOCK_TYPE,
                       st.SERVICE_CODE, t.PRODUCT_TYPE, t.COMPONENT_NAME, t.WATER_TYPE,
                       t.TARIFF_PER_CALL, t.KEPIL_TARIFF_PER_CALL, t.TARIFF_PER_TON,
                       t.EFFECTIVE_DATE, NVL(t.IS_ACTIVE, 1) AS IS_ACTIVE
                  FROM M_SERVICE_TARIFF t
                  JOIN M_BRANCH b ON b.BRANCH_ID = t.BRANCH_ID
                  JOIN M_PORT p ON p.PORT_ID = t.PORT_ID
                  LEFT JOIN M_DOCK d ON d.DOCK_ID = t.DOCK_ID
                  LEFT JOIN M_SERVICE_TYPE st ON st.SERVICE_TYPE_ID = t.SERVICE_TYPE_ID
                """;
    }

    private OperatorRecord mapOperator(ResultSet rs) throws SQLException {
        return new OperatorRecord(
                rs.getString("OPERATOR_ID"),
                rs.getString("CUSTOMER_CODE"),
                rs.getString("COMPANY_NAME"),
                rs.getString("NPWP"),
                rs.getString("INCENTIVE_STATUS"),
                rs.getBigDecimal("PPN_RATE"),
                rs.getBigDecimal("PPH_RATE"),
                rs.getString("SKTD_NUMBER"),
                rs.getInt("IS_ACTIVE") == 1);
    }

    private TariffRecord mapTariff(ResultSet rs) throws SQLException {
        return new TariffRecord(
                rs.getString("TARIFF_ID"),
                rs.getString("TARIFF_TYPE"),
                rs.getString("BRANCH_ID"),
                rs.getString("BRANCH_NAME"),
                rs.getString("PORT_ID"),
                rs.getString("PORT_NAME"),
                rs.getString("DOCK_ID"),
                rs.getString("DOCK_NAME"),
                rs.getString("DOCK_TYPE"),
                rs.getString("SERVICE_CODE"),
                rs.getString("PRODUCT_TYPE"),
                rs.getString("COMPONENT_NAME"),
                rs.getString("WATER_TYPE"),
                rs.getBigDecimal("TARIFF_PER_CALL"),
                rs.getBigDecimal("KEPIL_TARIFF_PER_CALL"),
                rs.getBigDecimal("TARIFF_PER_TON"),
                toLocalDate(rs.getObject("EFFECTIVE_DATE")),
                rs.getInt("IS_ACTIVE") == 1);
    }

    private LocalDate toLocalDate(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Date date) {
            return date.toLocalDate();
        }
        if (value instanceof Timestamp timestamp) {
            return timestamp.toLocalDateTime().toLocalDate();
        }
        if (value instanceof LocalDate date) {
            return date;
        }
        return LocalDate.parse(value.toString().substring(0, 10));
    }

    private String unitFor(String tariffType) {
        return "SANDAR".equals(tariffType) ? "CALL" : "TON";
    }

    private int boolNumber(Boolean value, boolean fallback) {
        return (value == null ? fallback : value) ? 1 : 0;
    }

    private BigDecimal defaultNumber(BigDecimal value, BigDecimal fallback) {
        return value == null ? fallback : value;
    }

    private String defaultString(String value, String fallback) {
        String cleaned = clean(value);
        return cleaned == null ? fallback : cleaned;
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
