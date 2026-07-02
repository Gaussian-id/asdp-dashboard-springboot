package com.asdp.dashboard.util;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Small helpers for reading the quoted-camelCase columns returned by the
 * Oracle procedures (e.g. AS "totalProduksi") out of the generic
 * Map&lt;String,Object&gt; rows produced by ColumnMapRowMapper - mirrors the
 * `Number(r["x"] ?? 0)` pattern used in the original OracleProvider.ts.
 */
public final class RowMapping {

    private RowMapping() {
    }

    public static String str(Map<String, Object> row, String key) {
        Object value = row.get(key);
        return value == null ? null : value.toString();
    }

    public static Number num(Map<String, Object> row, String key) {
        Object value = row.get(key);
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof Number number) {
            return number;
        }
        return new BigDecimal(value.toString());
    }
}
