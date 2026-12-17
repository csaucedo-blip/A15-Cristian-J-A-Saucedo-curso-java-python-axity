package com.axity.rentavehiculos.mapper;

import com.axity.rentavehiculos.dto.CategoryResponse;
import com.axity.rentavehiculos.dto.VehicleResponse;
import com.axity.rentavehiculos.entity.Category;
import com.axity.rentavehiculos.entity.Vehicle;

public class VehicleMapper {

    private VehicleMapper() {
    }

    public static VehicleResponse toResponse(Vehicle vehicle) {
        return new VehicleResponse(
                vehicle.getId(),
                vehicle.getPlate(),
                vehicle.getBrand(),
                vehicle.getModel(),
                vehicle.getYear(),
                vehicle.getColor(),
                vehicle.getDailyRate(),
                vehicle.getStatus().name(),
                vehicle.getCategory().getId(),
                vehicle.getCategory().getName()
        );
    }

    public static CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.getBaseRate()
        );
    }
}
