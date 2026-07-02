package com.asdp.dashboard.repository;

import com.asdp.dashboard.dto.ResolvedFilters;
import oracle.jdbc.OracleTypes;
import org.springframework.jdbc.core.ColumnMapRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.Types;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Calls the 7 existing Oracle stored procedures unchanged
 * (00-front-end/oracle/procedures.sql) via JdbcTemplate/SimpleJdbcCall - the
 * same procedures the Next.js OracleProvider called directly through
 * oracledb. No SQL was rewritten for this migration; only the caller moved
 * from Node to Java.
 */
@Repository
public class DashboardReadRepository {

    private final JdbcTemplate jdbcTemplate;

    public DashboardReadRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Map<String, Object>> getKpiSandar(ResolvedFilters f) {
        SimpleJdbcCall call = callFor("GET_KPI_SANDAR",
                new SqlParameter("p_port_id", Types.VARCHAR),
                new SqlParameter("p_branch_id", Types.VARCHAR),
                new SqlParameter("p_region_id", Types.VARCHAR),
                new SqlParameter("p_date_from", Types.DATE),
                new SqlParameter("p_date_to", Types.DATE),
                cursorParam());

        Map<String, Object> params = filterParams(f);
        return rows(call.execute(params));
    }

    public List<Map<String, Object>> getKpiService(String serviceCode, ResolvedFilters f) {
        SimpleJdbcCall call = callFor("GET_KPI_SERVICE",
                new SqlParameter("p_service_code", Types.VARCHAR),
                new SqlParameter("p_port_id", Types.VARCHAR),
                new SqlParameter("p_branch_id", Types.VARCHAR),
                new SqlParameter("p_region_id", Types.VARCHAR),
                new SqlParameter("p_date_from", Types.DATE),
                new SqlParameter("p_date_to", Types.DATE),
                cursorParam());

        Map<String, Object> params = filterParams(f);
        params.put("p_service_code", serviceCode);
        return rows(call.execute(params));
    }

    public List<Map<String, Object>> getChartRevenue(ResolvedFilters f) {
        SimpleJdbcCall call = callFor("GET_CHART_REVENUE",
                new SqlParameter("p_port_id", Types.VARCHAR),
                new SqlParameter("p_branch_id", Types.VARCHAR),
                new SqlParameter("p_region_id", Types.VARCHAR),
                new SqlParameter("p_date_from", Types.DATE),
                new SqlParameter("p_date_to", Types.DATE),
                cursorParam());

        return rows(call.execute(filterParams(f)));
    }

    public List<Map<String, Object>> getChartProduction(ResolvedFilters f) {
        SimpleJdbcCall call = callFor("GET_CHART_PRODUCTION",
                new SqlParameter("p_port_id", Types.VARCHAR),
                new SqlParameter("p_branch_id", Types.VARCHAR),
                new SqlParameter("p_region_id", Types.VARCHAR),
                new SqlParameter("p_date_from", Types.DATE),
                new SqlParameter("p_date_to", Types.DATE),
                cursorParam());

        return rows(call.execute(filterParams(f)));
    }

    public List<Map<String, Object>> getLatestServiceRequests(ResolvedFilters f, int limit) {
        SimpleJdbcCall call = callFor("GET_LATEST_SERVICE_REQUESTS",
                new SqlParameter("p_port_id", Types.VARCHAR),
                new SqlParameter("p_branch_id", Types.VARCHAR),
                new SqlParameter("p_region_id", Types.VARCHAR),
                new SqlParameter("p_date_from", Types.DATE),
                new SqlParameter("p_date_to", Types.DATE),
                new SqlParameter("p_limit", Types.NUMERIC),
                cursorParam());

        Map<String, Object> params = filterParams(f);
        params.put("p_limit", limit);
        return rows(call.execute(params));
    }

    public List<Map<String, Object>> getDockAvailability(ResolvedFilters f) {
        SimpleJdbcCall call = callFor("GET_DOCK_AVAILABILITY",
                new SqlParameter("p_port_id", Types.VARCHAR),
                new SqlParameter("p_branch_id", Types.VARCHAR),
                new SqlParameter("p_region_id", Types.VARCHAR),
                cursorParam());

        Map<String, Object> params = new HashMap<>();
        params.put("p_port_id", f.portId());
        params.put("p_branch_id", f.branchId());
        params.put("p_region_id", f.regionId());
        return rows(call.execute(params));
    }

    public List<Map<String, Object>> getFilterOptions() {
        SimpleJdbcCall call = callFor("GET_FILTER_OPTIONS", cursorParam());
        return rows(call.execute(Map.of()));
    }

    // ─── helpers ────────────────────────────────────────────────────────────

    private SimpleJdbcCall callFor(String procedureName, org.springframework.jdbc.core.SqlParameter... params) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withProcedureName(procedureName)
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(params);
    }

    private SqlOutParameter cursorParam() {
        return new SqlOutParameter("p_result", OracleTypes.CURSOR, new ColumnMapRowMapper());
    }

    private Map<String, Object> filterParams(ResolvedFilters f) {
        Map<String, Object> params = new HashMap<>();
        params.put("p_port_id", f.portId());
        params.put("p_branch_id", f.branchId());
        params.put("p_region_id", f.regionId());
        params.put("p_date_from", toSqlDate(f.dateFrom()));
        params.put("p_date_to", toSqlDate(f.dateTo()));
        return params;
    }

    private Date toSqlDate(LocalDate date) {
        return date == null ? null : Date.valueOf(date);
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> rows(Map<String, Object> callResult) {
        Object result = callResult.get("p_result");
        return result == null ? List.of() : (List<Map<String, Object>>) result;
    }
}
