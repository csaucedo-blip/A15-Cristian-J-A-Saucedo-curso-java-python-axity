package com.axity.rentavehiculos.service;

import com.axity.rentavehiculos.dto.RentalRequest;
import com.axity.rentavehiculos.dto.RentalResponse;
import com.axity.rentavehiculos.dto.ReturnRequest;
import com.axity.rentavehiculos.entity.*;
import com.axity.rentavehiculos.exception.BusinessException;
import com.axity.rentavehiculos.repository.CustomerRepository;
import com.axity.rentavehiculos.repository.EmployeeRepository;
import com.axity.rentavehiculos.repository.RentalRepository;
import com.axity.rentavehiculos.repository.VehicleRepository;
import com.axity.rentavehiculos.service.impl.RentalServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RentalServiceImplTest {

    @Mock
    private RentalRepository rentalRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private VehicleRepository vehicleRepository;
    @Mock
    private EmployeeRepository employeeRepository;

    private RentalServiceImpl rentalService;

    private Customer customer;
    private Vehicle vehicle;
    private Employee employee;

    @BeforeEach
    void setUp() {
        rentalService = new RentalServiceImpl(rentalRepository, customerRepository,
                vehicleRepository, employeeRepository, 18, 30);

        customer = new Customer();
        customer.setId(1L);
        customer.setFullName("Cliente Prueba");
        customer.setBirthDate(LocalDate.of(1990, 1, 1));

        Category category = new Category();
        category.setId(1L);
        category.setName("Sedan");

        vehicle = new Vehicle();
        vehicle.setId(10L);
        vehicle.setPlate("AAA-111-A");
        vehicle.setBrand("Toyota");
        vehicle.setModel("Corolla");
        vehicle.setDailyRate(new BigDecimal("500.00"));
        vehicle.setStatus(VehicleStatus.DISPONIBLE);
        vehicle.setCategory(category);

        employee = new Employee();
        employee.setId(1L);
        employee.setEmployeeNumber("EMP001");
    }

    private void mockFindData() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(vehicleRepository.findById(10L)).thenReturn(Optional.of(vehicle));
        when(employeeRepository.findByEmployeeNumber("EMP001")).thenReturn(Optional.of(employee));
    }

    @Test
    void createRental_ok_vehicleQuedaRentado() {
        mockFindData();
        when(rentalRepository.existsByVehicleIdAndStatus(10L, RentalStatus.ACTIVA)).thenReturn(false);
        when(rentalRepository.save(any(Rental.class))).thenAnswer(inv -> inv.getArgument(0));

        LocalDate start = LocalDate.now();
        RentalRequest request = new RentalRequest(1L, 10L, start, start.plusDays(3));

        RentalResponse response = rentalService.create(request, "EMP001");

        assertEquals("ACTIVA", response.status());
        assertEquals("DISPONIBLE", response.vehicleStatusStart());
        assertEquals(0, new BigDecimal("1500.00").compareTo(response.estimatedTotal()));
        assertEquals(VehicleStatus.RENTADO, vehicle.getStatus());
        verify(vehicleRepository).save(vehicle);
    }

    @Test
    void createRental_vehiculoNoDisponible_lanzaError() {
        mockFindData();
        vehicle.setStatus(VehicleStatus.EN_MANTENIMIENTO);

        LocalDate start = LocalDate.now();
        RentalRequest request = new RentalRequest(1L, 10L, start, start.plusDays(2));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> rentalService.create(request, "EMP001"));
        assertTrue(ex.getMessage().contains("no esta disponible"));
        verify(rentalRepository, never()).save(any());
    }

    @Test
    void createRental_fechaFinAntesDeInicio_lanzaError() {
        mockFindData();
        LocalDate start = LocalDate.now().plusDays(5);
        RentalRequest request = new RentalRequest(1L, 10L, start, start.minusDays(1));

        assertThrows(BusinessException.class, () -> rentalService.create(request, "EMP001"));
    }

    @Test
    void createRental_clienteMenorDeEdad_lanzaError() {
        mockFindData();
        customer.setBirthDate(LocalDate.now().minusYears(17));
        LocalDate start = LocalDate.now();
        RentalRequest request = new RentalRequest(1L, 10L, start, start.plusDays(1));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> rentalService.create(request, "EMP001"));
        assertTrue(ex.getMessage().contains("18"));
    }

    @Test
    void createRental_masDeTreintaDias_lanzaError() {
        mockFindData();
        LocalDate start = LocalDate.now();
        RentalRequest request = new RentalRequest(1L, 10L, start, start.plusDays(31));

        assertThrows(BusinessException.class, () -> rentalService.create(request, "EMP001"));
    }

    @Test
    void registerReturn_ok_vehiculoQuedaDisponible() {
        Rental rental = activeRental();
        when(rentalRepository.findById(5L)).thenReturn(Optional.of(rental));
        when(rentalRepository.save(any(Rental.class))).thenAnswer(inv -> inv.getArgument(0));

        ReturnRequest request = new ReturnRequest(rental.getStartDate().plusDays(2), VehicleStatus.DISPONIBLE, "Sin daños");
        RentalResponse response = rentalService.registerReturn(5L, request);

        assertEquals("FINALIZADA", response.status());
        assertEquals(0, new BigDecimal("1000.00").compareTo(response.finalTotal()));
        assertEquals(VehicleStatus.DISPONIBLE, vehicle.getStatus());
    }

    @Test
    void registerReturn_conFallas_vehiculoQuedaEnMantenimiento() {
        Rental rental = activeRental();
        when(rentalRepository.findById(5L)).thenReturn(Optional.of(rental));
        when(rentalRepository.save(any(Rental.class))).thenAnswer(inv -> inv.getArgument(0));

        ReturnRequest request = new ReturnRequest(rental.getStartDate().plusDays(1),
                VehicleStatus.EN_MANTENIMIENTO, "Falla en frenos");
        rentalService.registerReturn(5L, request);

        assertEquals(VehicleStatus.EN_MANTENIMIENTO, vehicle.getStatus());
    }

    @Test
    void registerReturn_rentaYaFinalizada_lanzaError() {
        Rental rental = activeRental();
        rental.setStatus(RentalStatus.FINALIZADA);
        when(rentalRepository.findById(5L)).thenReturn(Optional.of(rental));

        ReturnRequest request = new ReturnRequest(LocalDate.now(), VehicleStatus.DISPONIBLE, null);
        assertThrows(BusinessException.class, () -> rentalService.registerReturn(5L, request));
    }

    @Test
    void calculateDays_mismoDia_cobraUnDia() {
        LocalDate today = LocalDate.now();
        assertEquals(1, RentalServiceImpl.calculateDays(today, today));
        assertEquals(4, RentalServiceImpl.calculateDays(today, today.plusDays(4)));
    }

    private Rental activeRental() {
        vehicle.setStatus(VehicleStatus.RENTADO);
        Rental rental = new Rental();
        rental.setId(5L);
        rental.setCustomer(customer);
        rental.setVehicle(vehicle);
        rental.setEmployee(employee);
        rental.setStartDate(LocalDate.now().minusDays(3));
        rental.setEndDate(LocalDate.now());
        rental.setDailyRate(new BigDecimal("500.00"));
        rental.setEstimatedTotal(new BigDecimal("1500.00"));
        rental.setStatus(RentalStatus.ACTIVA);
        rental.setVehicleStatusStart(VehicleStatus.DISPONIBLE);
        return rental;
    }
}
