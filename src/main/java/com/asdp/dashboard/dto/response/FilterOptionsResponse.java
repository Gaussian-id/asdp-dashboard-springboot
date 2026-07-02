package com.asdp.dashboard.dto.response;

import java.util.List;

/** Mirrors RpcFilterOptions in 00-front-end/src/types/erd/dashboard.ts */
public record FilterOptionsResponse(
        List<FilterOptionItem> regions,
        List<FilterOptionItem> branches,
        List<FilterOptionItem> ports) {
}
