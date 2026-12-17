package com.axity.rentavehiculos.service.impl;

import com.axity.rentavehiculos.dto.RentalRequest;
import com.axity.rentavehiculos.dto.RentalResponse;
import com.axity.rentavehiculos.dto.ReturnRequest;
import com.axity.rentavehiculos.entity.Customer;
import com.axity.rentavehiculos.entity.Employee;
import com.axity.rentavehiculos.entity.Rental;
import com.axity.rentavehiculos.entity.RentalStatus;
import com.axity.rentavehiculos.entity.Vehicle;
import com.axity.rentavehiculos.entity.VehicleStatus;
import com.axity.rentavehiculos.exception.BusinessException;
import com.axity.rentavehiculos.exception.ResourceNotFoundException;
import com.axity.rentavehiculos.mapper.RentalMapper;
import com.axity.rentavehiculos.repository.CustomerRepository;
import com.axity.rentavehiculos.repository.EmployeeRepository;
import com.axity.rentavehiculos.repository.RentalRepository;
import com.axity.rentavehiculos.repository.VehicleRepository;
import com.axity.rentavehiculos.service.RentalService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class RentalServiceImpl implements RentalService {

    private final RentalRepository rentalRepository;
    private final CustomerRepository customerRepository;
    private final VehicleRepository vehicleRepository;
    private final EmployeeRepository employeeRepository;
    private final int minAge;
    private final int maxDays;

    public RentalServiceImpl(RentalRepository rentalRepository,
                             CustomerRepository customerRepository,
                             VehicleRepository vehicleRepository,
                             EmployeeRepository employeeRepository,
                             @Value("${app.rental.min-age:18}") int minAge,
                             @Value("${app.rental.max-days:30}") int maxDays) {
        this.rentalRepository = rentalRepository;
        this.customerRepository = customerRepository;
        this.vehicleRepository = vehicleRepository;
        this.employeeRepository = employeeRepository;
        this.minAge = minAge;
        this.maxDays = maxDays;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RentalResponse> findAll(RentalStatus status) {
        List<Rental> rentals = (status == null)
                ? rentalRepository.findAllByOrderByIdDesc()
                : rentalRepository.findByStatusOrderByStartDateDesc(status);
        return rentals.stream().map(RentalMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RentalResponse findById(Long id) {
        return RentalMapper.toResponse(getRental(id));
    }

    @Override
    @Transactional
    public RentalResponse create(RentalRequest request, String employeeNumber) {
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("No existe el cliente con id " + request.customerId()));
        Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("No existe el vehiculo con id " + request.vehicleId()));
        Employee employee = employeeRepository.findByEmployeeNumber(employeeNumber)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el empleado " + employeeNumber));

        validateDates(request.startDate(), request.endDate());
        validateCustomerAge(customer);

        // Regla principal: solo se rentan vehiculos disponibles
        if (vehicle.getStatus() != VehicleStatus.DISPONIBLE) {
            throw new BusinessException("El vehiculo " + vehicle.getPlate()
                    + " no esta disponible. Estado actual: " + vehicle.getStatus());
        }
        if (rentalRepository.existsByVehicleIdAndStatus(vehicle.getId(), RentalStatus.ACTIVA)) {
            throw new BusinessException("El vehiculo " + vehicle.getPlate() + " ya tiene una renta activa");
        }

        long days = calculateDays(request.startDate(), request.endDate());

        Rental rental = new Rental();
        rental.setCustomer(customer);
        rental.setVehicle(vehicle);
        rental.setEmployee(employee);
        rental.setStartDate(request.startDate());
        rental.setEndDate(request.endDate());
        rental.setDailyRate(vehicle.getDailyRate());
        rental.setEstimatedTotal(vehicle.getDailyRate().multiply(BigDecimal.valueOf(days)));
        rental.setStatus(RentalStatus.ACTIVA);
        rental.setVehicleStatusStart(vehicle.getStatus());

        // Mientras la renta este activa el vehiculo no se puede asignar a otra
        vehicle.setStatus(VehicleStatus.RENTADO);
        vehicleRepository.save(vehicle);

        return RentalMapper.toResponse(rentalRepository.save(rental));
    }

    @Override
    @Transactional
    public RentalResponse registerReturn(Long id, ReturnRequest request) {
        Rental rental = getRental(id);

        if (rental.getStatus() != RentalStatus.ACTIVA) {
            throw new BusinessException("La renta " + id + " ya fue finalizada");
        }
        if (request.returnDate().isBefore(rental.getStartDate())) {
            throw new BusinessException("La fecha de devolucion no puede ser anterior al inicio de la renta");
        }
        if (request.vehicleStatus() == VehicleStatus.RENTADO) {
            throw new BusinessException("Al devolver, el vehiculo debe quedar DISPONIBLE o EN_MANTENIMIENTO");
        }

        long days = calculateDays(rental.getStartDate(), request.returnDate());

        rental.setReturnDate(request.returnDate());
        rental.setVehicleStatusEnd(request.vehicleStatus());
        rental.setReturnNotes(request.notes());
        rental.setFinalTotal(rental.getDailyRate().multiply(BigDecimal.valueOf(days)));
        rental.setStatus(RentalStatus.FINALIZADA);

        // Se libera el vehiculo (o se manda a mantenimiento si regreso con fallas)
        Vehicle vehicle = rental.getVehicle();
        vehicle.setStatus(request.vehicleStatus());
        vehicleRepository.save(vehicle);

        return RentalMapper.toResponse(rentalRepository.save(rental));
    }

    /**
     * Calcula los dias a cobrar. Si se entrega el mismo dia se cobra 1 dia.
     */
    public static long calculateDays(LocalDate start, LocalDate end) {
        long days = ChronoUnit.DAYS.between(start, end);
        return Math.max(days, 1);
    }

    private void validateDates(LocalDate startDate, LocalDate endDate) {
        if (startDate.isBefore(LocalDate.now())) {
            throw new BusinessException("La fecha de inicio no puede ser anterior a hoy");
        }
        if (endDate.isBefore(startDate)) {
            throw new BusinessException("La fecha de fin debe ser igual o posterior a la fecha de inicio");
        }
        if (ChronoUnit.DAYS.between(startDate, endDate) > maxDays) {
            throw new BusinessException("La renta no puede durar mas de " + maxDays + " dias");
        }
    }

    private void validateCustomerAge(Customer customer) {
        int age = Period.between(customer.getBirthDate(), LocalDate.now()).getYears();
        if (age < minAge) {
            throw new BusinessException("El cliente debe tener al menos " + minAge + " años para rentar");
        }
    }

    private Rental getRental(Long id) {
        return rentalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la renta con id " + id));
    }
}
