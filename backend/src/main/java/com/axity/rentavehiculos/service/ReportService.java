package com.axity.rentavehiculos.service;

import com.axity.rentavehiculos.dto.AvailabilityReport;
import com.axity.rentavehiculos.dto.RentalResponse;
import com.axity.rentavehiculos.dto.RentalsReport;

import java.time.LocalDate;
import java.util.List;

public interface ReportService {

    RentalsReport rentalsReport(LocalDate from, LocalDate to);

    List<RentalResponse> activeRentals();

    AvailabilityReport availability();
}
