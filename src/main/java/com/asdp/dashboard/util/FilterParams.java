package com.asdp.dashboard.util;

import com.asdp.dashboard.dto.ResolvedFilters;
import com.asdp.dashboard.exception.ApiException;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Parses the shared query-string filters (portId/branchId/regionId/dateFrom/dateTo). */
public final class FilterParams {

    private FilterParams() {
    }

    public static ResolvedFilters resolve(String portId, String branchId, String regionId,
                                           String dateFrom, String dateTo) {
        return new ResolvedFilters(
                blankToNull(portId),
                blankToNull(branchId),
                blankToNull(regionId),
                parseDate(dateFrom),
                parseDate(dateTo));
    }

    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }

    private static LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value.length() > 10 ? value.substring(0, 10) : value);
        } catch (DateTimeParseException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR",
                    "Invalid date value '" + value + "', expected ISO format yyyy-MM-dd");
        }
    }
}
