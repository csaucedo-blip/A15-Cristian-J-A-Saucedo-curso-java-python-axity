package com.axity.rentavehiculos.service;

import com.axity.rentavehiculos.dto.VehicleRequest;
import com.axity.rentavehiculos.dto.VehicleResponse;
import com.axity.rentavehiculos.entity.Category;
import com.axity.rentavehiculos.entity.Vehicle;
import com.axity.rentavehiculos.entity.VehicleStatus;
import com.axity.rentavehiculos.exception.BusinessException;
import com.axity.rentavehiculos.repository.CategoryRepository;
import com.axity.rentavehiculos.repository.RentalRepository;
import com.axity.rentavehiculos.repository.VehicleRepository;
import com.axity.rentavehiculos.service.impl.VehicleServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VehicleServiceImplTest {

    @Mock
    private VehicleRepository vehicleRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private RentalRepository rentalRepository;

    @InjectMocks
    private VehicleServiceImpl vehicleService;

    @Test
    void create_sinTarifa_usaTarifaDeLaCategoria() {
        Category category = new Category();
        category.setId(1L);
        category.setName("SUV");
        category.setBaseRate(new BigDecimal("950.00"));

        when(vehicleRepository.existsByPlateIgnoreCase("XYZ-123-A")).thenReturn(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(inv -> inv.getArgument(0));

        VehicleRequest request = new VehicleRequest("xyz-123-a", "Mazda", "CX-5", 2024, "Azul", null, 1L);
        VehicleResponse response = vehicleService.create(request);

        assertEquals("XYZ-123-A", response.plate());
        assertEquals("DISPONIBLE", response.status());
        assertEquals(0, new BigDecimal("950.00").compareTo(response.dailyRate()));
    }

    @Test
    void create_placaRepetida_lanzaError() {
        when(vehicleRepository.existsByPlateIgnoreCase("ABC-123-A")).thenReturn(true);
        VehicleRequest request = new VehicleRequest("ABC-123-A", "Nissan", "March", 2022, "Blanco", null, 1L);

        assertThrows(BusinessException.class, () -> vehicleService.create(request));
    }

    @Test
    void changeStatus_aRentado_noSePermite() {
        Vehicle vehicle = new Vehicle();
        vehicle.setId(1L);
        vehicle.setStatus(VehicleStatus.DISPONIBLE);
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));

        assertThrows(BusinessException.class, () -> vehicleService.changeStatus(1L, VehicleStatus.RENTADO));
    }
}
