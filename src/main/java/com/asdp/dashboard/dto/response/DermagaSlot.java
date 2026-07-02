package com.asdp.dashboard.dto.response;

/** Shared shape for dock/terminal occupancy - used by both kpi-sandar and dock-availability. */
public record DermagaSlot(String dockType, String label, long occupied, long total) {
}
