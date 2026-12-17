package com.axity.rentavehiculos.dto;

import java.math.BigDecimal;

public record VehicleResponse(
        Long id,
        String plate,
        String brand,
        String model,
        Integer year,
        String color,
        BigDecimal dailyRate,
        String status,
        Long categoryId,
        String categoryName
) {
}
