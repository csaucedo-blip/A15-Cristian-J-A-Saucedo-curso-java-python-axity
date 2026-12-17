package com.axity.rentavehiculos.dto;

import java.util.List;

public record AvailabilityReport(
        long totalVehicles,
        long available,
        long rented,
        long inMaintenance,
        List<VehicleResponse> availableVehicles
) {
}
