package com.asdp.dashboard.service;

import com.asdp.dashboard.dto.ResolvedFilters;
import com.asdp.dashboard.dto.response.DermagaSlot;
import com.asdp.dashboard.dto.response.DockAvailabilityResponse;
import com.asdp.dashboard.dto.response.FilterOptionItem;
import com.asdp.dashboard.dto.response.FilterOptionsResponse;
import com.asdp.dashboard.dto.response.KpiSandarResponse;
import com.asdp.dashboard.dto.response.KpiServiceResponse;
import com.asdp.dashboard.dto.response.ProductionBarResponse;
import com.asdp.dashboard.dto.response.RevenueSliceResponse;
import com.asdp.dashboard.dto.response.ServiceRequestResponse;
import com.asdp.dashboard.repository.DashboardReadRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.asdp.dashboard.util.RowMapping.num;
import static com.asdp.dashboard.util.RowMapping.str;

/**
 * Maps rows from DashboardReadRepository (raw stored-procedure output) into
 * the response DTOs. This is a 1:1 port of the mapping logic that used to
 * live in 00-front-end/src/providers/OracleProvider.ts.
 */
@Service
public class DashboardReadService {

    private final DashboardReadRepository repository;

    public DashboardReadService(DashboardReadRepository repository) {
        this.repository = repository;
    }

    public KpiSandarResponse getKpiSandar(ResolvedFilters filters) {
        List<Map<String, Object>> rows = repository.getKpiSandar(filters);
        Map<String, Object> first = rows.isEmpty() ? Map.of() : rows.get(0);

        List<DermagaSlot> dermaga = rows.stream()
                .map(r -> new DermagaSlot(
                        str(r, "dockType"),
                        str(r, "label"),
                        num(r, "occupied").longValue(),
                        num(r, "total").longValue()))
                .toList();

        return new KpiSandarResponse(
                num(first, "totalProduksi").doubleValue(),
                num(first, "totalPendapatan").doubleValue(),
                num(first, "pendapatanTrend").doubleValue(),
                num(first, "kapalBeroperasi").longValue(),
                dermaga);
    }

    public KpiServiceResponse getKpiService(String serviceCode, ResolvedFilters filters) {
        List<Map<String, Object>> rows = repository.getKpiService(serviceCode, filters);
        Map<String, Object> r = rows.isEmpty() ? Map.of() : rows.get(0);

        return new KpiServiceResponse(
                str(r, "serviceCode"),
                str(r, "serviceName"),
                str(r, "unit"),
                num(r, "totalProduksi").doubleValue(),
                num(r, "totalPendapatan").doubleValue(),
                num(r, "pendapatanTrend").doubleValue(),
                num(r, "kapal").longValue());
    }

    public List<RevenueSliceResponse> getChartRevenue(ResolvedFilters filters) {
        return repository.getChartRevenue(filters).stream()
                .map(r -> new RevenueSliceResponse(
                        str(r, "serviceCode"),
                        str(r, "serviceName"),
                        num(r, "total").doubleValue(),
                        num(r, "percentage").doubleValue()))
                .toList();
    }

    public List<ProductionBarResponse> getChartProduction(ResolvedFilters filters) {
        return repository.getChartProduction(filters).stream()
                .map(r -> new ProductionBarResponse(
                        str(r, "serviceCode"),
                        str(r, "serviceName"),
                        num(r, "value").doubleValue(),
                        str(r, "unit")))
                .toList();
    }

    public List<ServiceRequestResponse> getLatestServiceRequests(ResolvedFilters filters, int limit) {
        return repository.getLatestServiceRequests(filters, limit).stream()
                .map(r -> new ServiceRequestResponse(
                        str(r, "serviceOrderId"),
                        str(r, "serviceOrderNo"),
                        str(r, "shipName"),
                        str(r, "status"),
                        str(r, "createdDate")))
                .toList();
    }

    public DockAvailabilityResponse getDockAvailability(ResolvedFilters filters) {
        List<Map<String, Object>> rows = repository.getDockAvailability(filters);
        String portName = rows.isEmpty() ? "Pelabuhan" : str(rows.get(0), "portName");
        if (portName == null) {
            portName = "Pelabuhan";
        }

        List<DermagaSlot> terminals = rows.stream()
                .map(r -> new DermagaSlot(
                        str(r, "dockType"),
                        str(r, "label"),
                        num(r, "occupied").longValue(),
                        num(r, "total").longValue()))
                .toList();

        return new DockAvailabilityResponse(portName, terminals);
    }

    public FilterOptionsResponse getFilterOptions() {
        List<Map<String, Object>> rows = repository.getFilterOptions();

        List<FilterOptionItem> regions = new ArrayList<>();
        List<FilterOptionItem> branches = new ArrayList<>();
        List<FilterOptionItem> ports = new ArrayList<>();

        for (Map<String, Object> r : rows) {
            FilterOptionItem item = new FilterOptionItem(str(r, "id"), str(r, "label"), str(r, "parentId"));
            String type = str(r, "type");
            if ("region".equals(type)) {
                regions.add(item);
            } else if ("branch".equals(type)) {
                branches.add(item);
            } else if ("port".equals(type)) {
                ports.add(item);
            }
        }

        return new FilterOptionsResponse(regions, branches, ports);
    }
}
