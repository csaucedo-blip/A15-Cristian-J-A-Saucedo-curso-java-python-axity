package com.axity.rentavehiculos.service.impl;

import com.axity.rentavehiculos.dto.CategoryResponse;
import com.axity.rentavehiculos.dto.VehicleRequest;
import com.axity.rentavehiculos.dto.VehicleResponse;
import com.axity.rentavehiculos.entity.Category;
import com.axity.rentavehiculos.entity.Vehicle;
import com.axity.rentavehiculos.entity.VehicleStatus;
import com.axity.rentavehiculos.exception.BusinessException;
import com.axity.rentavehiculos.exception.ResourceNotFoundException;
import com.axity.rentavehiculos.mapper.VehicleMapper;
import com.axity.rentavehiculos.repository.CategoryRepository;
import com.axity.rentavehiculos.repository.RentalRepository;
import com.axity.rentavehiculos.repository.VehicleRepository;
import com.axity.rentavehiculos.service.VehicleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;
    private final CategoryRepository categoryRepository;
    private final RentalRepository rentalRepository;

    public VehicleServiceImpl(VehicleRepository vehicleRepository,
                              CategoryRepository categoryRepository,
                              RentalRepository rentalRepository) {
        this.vehicleRepository = vehicleRepository;
        this.categoryRepository = categoryRepository;
        this.rentalRepository = rentalRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleResponse> findAll(VehicleStatus status) {
        List<Vehicle> vehicles = (status == null)
                ? vehicleRepository.findAllByOrderByIdAsc()
                : vehicleRepository.findByStatusOrderByBrandAsc(status);
        return vehicles.stream().map(VehicleMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleResponse findById(Long id) {
        return VehicleMapper.toResponse(getVehicle(id));
    }

    @Override
    @Transactional
    public VehicleResponse create(VehicleRequest request) {
        String plate = request.plate().trim().toUpperCase();
        if (vehicleRepository.existsByPlateIgnoreCase(plate)) {
            throw new BusinessException("Ya existe un vehiculo con la placa " + plate);
        }
        Vehicle vehicle = new Vehicle();
        fillVehicle(vehicle, request, plate);
        // Todo vehiculo nuevo entra como disponible
        vehicle.setStatus(VehicleStatus.DISPONIBLE);
        return VehicleMapper.toResponse(vehicleRepository.save(vehicle));
    }

    @Override
    @Transactional
    public VehicleResponse update(Long id, VehicleRequest request) {
        Vehicle vehicle = getVehicle(id);
        String plate = request.plate().trim().toUpperCase();
        if (vehicleRepository.existsByPlateIgnoreCaseAndIdNot(plate, id)) {
            throw new BusinessException("Ya existe otro vehiculo con la placa " + plate);
        }
        fillVehicle(vehicle, request, plate);
        return VehicleMapper.toResponse(vehicleRepository.save(vehicle));
    }

    @Override
    @Transactional
    public VehicleResponse changeStatus(Long id, VehicleStatus status) {
        Vehicle vehicle = getVehicle(id);
        // El estado RENTADO solo lo pone el sistema al registrar una renta
        if (status == VehicleStatus.RENTADO) {
            throw new BusinessException("El estado RENTADO solo se asigna al registrar una renta");
        }
        if (vehicle.getStatus() == VehicleStatus.RENTADO) {
            throw new BusinessException("El vehiculo esta rentado, primero registra la devolucion");
        }
        vehicle.setStatus(status);
        return VehicleMapper.toResponse(vehicleRepository.save(vehicle));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Vehicle vehicle = getVehicle(id);
        if (rentalRepository.existsByVehicleId(id)) {
            throw new BusinessException("No se puede eliminar el vehiculo porque tiene rentas registradas");
        }
        vehicleRepository.delete(vehicle);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> findCategories() {
        return categoryRepository.findAll().stream().map(VehicleMapper::toResponse).toList();
    }

    private void fillVehicle(Vehicle vehicle, VehicleRequest request, String plate) {
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("No existe la categoria con id " + request.categoryId()));
        vehicle.setPlate(plate);
        vehicle.setBrand(request.brand().trim());
        vehicle.setModel(request.model().trim());
        vehicle.setYear(request.year());
        vehicle.setColor(request.color().trim());
        vehicle.setCategory(category);
        // Si no mandan tarifa se toma la de la categoria
        vehicle.setDailyRate(request.dailyRate() != null ? request.dailyRate() : category.getBaseRate());
    }

    private Vehicle getVehicle(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el vehiculo con id " + id));
    }
}
