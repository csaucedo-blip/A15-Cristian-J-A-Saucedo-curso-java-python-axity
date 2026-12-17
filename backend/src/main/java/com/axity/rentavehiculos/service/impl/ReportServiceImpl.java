package com.axity.rentavehiculos.service.impl;

import com.axity.rentavehiculos.dto.AvailabilityReport;
import com.axity.rentavehiculos.dto.RentalResponse;
import com.axity.rentavehiculos.dto.RentalsReport;
import com.axity.rentavehiculos.dto.VehicleResponse;
import com.axity.rentavehiculos.entity.Rental;
import com.axity.rentavehiculos.entity.RentalStatus;
import com.axity.rentavehiculos.entity.VehicleStatus;
import com.axity.rentavehiculos.exception.BusinessException;
import com.axity.rentavehiculos.mapper.RentalMapper;
import com.axity.rentavehiculos.mapper.VehicleMapper;
import com.axity.rentavehiculos.repository.RentalRepository;
import com.axity.rentavehiculos.repository.VehicleRepository;
import com.axity.rentavehiculos.service.ReportService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class ReportServiceImpl implements ReportService {

    private final RentalRepository rentalRepository;
    private final VehicleRepository vehicleRepository;

    public ReportServiceImpl(RentalRepository rentalRepository, VehicleRepository vehicleRepository) {
        this.rentalRepository = rentalRepository;
        this.vehicleRepository = vehicleRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public RentalsReport rentalsReport(LocalDate from, LocalDate to) {
        List<Rental> rentals;
        if (from != null && to != null) {
            if (to.isBefore(from)) {
                throw new BusinessException("La fecha final del reporte debe ser mayor o igual a la inicial");
            }
            rentals = rentalRepository.findByStartDateBetweenOrderByStartDateDesc(from, to);
        } else {
            rentals = rentalRepository.findAllByOrderByIdDesc();
        }

        long active = rentals.stream().filter(r -> r.getStatus() == RentalStatus.ACTIVA).count();
        long finished = rentals.size() - active;

        // Ingreso: solo se suman las rentas ya finalizadas (las que ya se cobraron)
        BigDecimal income = rentals.stream()
                .filter(r -> r.getFinalTotal() != null)
                .map(Rental::getFinalTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<RentalResponse> list = rentals.stream().map(RentalMapper::toResponse).toList();
        return new RentalsReport(rentals.size(), active, finished, income, list);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RentalResponse> activeRentals() {
        return rentalRepository.findByStatusOrderByStartDateDesc(RentalStatus.ACTIVA)
                .stream().map(RentalMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AvailabilityReport availability() {
        long available = vehicleRepository.countByStatus(VehicleStatus.DISPONIBLE);
        long rented = vehicleRepository.countByStatus(VehicleStatus.RENTADO);
        long maintenance = vehicleRepository.countByStatus(VehicleStatus.EN_MANTENIMIENTO);
        List<VehicleResponse> availableVehicles = vehicleRepository
                .findByStatusOrderByBrandAsc(VehicleStatus.DISPONIBLE)
                .stream().map(VehicleMapper::toResponse).toList();
        return new AvailabilityReport(vehicleRepository.count(), available, rented, maintenance, availableVehicles);
    }
}
