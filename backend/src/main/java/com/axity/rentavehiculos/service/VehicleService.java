package com.axity.rentavehiculos.service;

import com.axity.rentavehiculos.dto.CategoryResponse;
import com.axity.rentavehiculos.dto.VehicleRequest;
import com.axity.rentavehiculos.dto.VehicleResponse;
import com.axity.rentavehiculos.entity.VehicleStatus;

import java.util.List;

public interface VehicleService {

    List<VehicleResponse> findAll(VehicleStatus status);

    VehicleResponse findById(Long id);

    VehicleResponse create(VehicleRequest request);

    VehicleResponse update(Long id, VehicleRequest request);

    VehicleResponse changeStatus(Long id, VehicleStatus status);

    void delete(Long id);

    List<CategoryResponse> findCategories();
}
