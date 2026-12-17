package com.axity.rentavehiculos.controller;

import com.axity.rentavehiculos.dto.AvailabilityReport;
import com.axity.rentavehiculos.dto.RentalResponse;
import com.axity.rentavehiculos.dto.RentalsReport;
import com.axity.rentavehiculos.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    // Rentas realizadas (opcional: filtrar por rango de fechas de inicio)
    @GetMapping("/rentals")
    public RentalsReport rentals(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return reportService.rentalsReport(from, to);
    }

    @GetMapping("/active-rentals")
    public List<RentalResponse> activeRentals() {
        return reportService.activeRentals();
    }

    @GetMapping("/availability")
    public AvailabilityReport availability() {
        return reportService.availability();
    }
}
