package com.axity.rentavehiculos.controller;

import com.axity.rentavehiculos.dto.CategoryResponse;
import com.axity.rentavehiculos.dto.VehicleRequest;
import com.axity.rentavehiculos.dto.VehicleResponse;
import com.axity.rentavehiculos.dto.VehicleStatusRequest;
import com.axity.rentavehiculos.entity.VehicleStatus;
import com.axity.rentavehiculos.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @GetMapping("/vehicles")
    public List<VehicleResponse> findAll(@RequestParam(required = false) VehicleStatus status) {
        return vehicleService.findAll(status);
    }

    // Consulta de disponibilidad
    @GetMapping("/vehicles/available")
    public List<VehicleResponse> findAvailable() {
        return vehicleService.findAll(VehicleStatus.DISPONIBLE);
    }

    @GetMapping("/vehicles/{id}")
    public VehicleResponse findById(@PathVariable Long id) {
        return vehicleService.findById(id);
    }

    @PostMapping("/vehicles")
    public ResponseEntity<VehicleResponse> create(@Valid @RequestBody VehicleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vehicleService.create(request));
    }

    @PutMapping("/vehicles/{id}")
    public VehicleResponse update(@PathVariable Long id, @Valid @RequestBody VehicleRequest request) {
        return vehicleService.update(id, request);
    }

    @PatchMapping("/vehicles/{id}/status")
    public VehicleResponse changeStatus(@PathVariable Long id, @Valid @RequestBody VehicleStatusRequest request) {
        return vehicleService.changeStatus(id, request.status());
    }

    @DeleteMapping("/vehicles/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        vehicleService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/categories")
    public List<CategoryResponse> findCategories() {
        return vehicleService.findCategories();
    }
}
