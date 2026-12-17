package com.axity.rentavehiculos.dto;

import java.math.BigDecimal;
import java.util.List;

public record RentalsReport(
        long totalRentals,
        long activeRentals,
        long finishedRentals,
        BigDecimal totalIncome,
        List<RentalResponse> rentals
) {
}
