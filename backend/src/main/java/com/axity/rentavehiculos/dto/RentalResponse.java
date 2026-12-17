package com.axity.rentavehiculos.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RentalResponse(
        Long id,
        Long customerId,
        String customerName,
        Long vehicleId,
        String vehicleDescription,
        String plate,
        String employeeNumber,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal dailyRate,
        BigDecimal estimatedTotal,
        String status,
        String vehicleStatusStart,
        LocalDate returnDate,
        String vehicleStatusEnd,
        BigDecimal finalTotal,
        String returnNotes
) {
}
