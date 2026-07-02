package com.asdp.dashboard.dto.response;

import java.util.List;

/** Mirrors RpcDockAvailability in 00-front-end/src/types/erd/dashboard.ts */
public record DockAvailabilityResponse(String portName, List<DermagaSlot> terminals) {
}
