package com.axity.rentavehiculos.mapper;

import com.axity.rentavehiculos.dto.RentalResponse;
import com.axity.rentavehiculos.entity.Rental;

public class RentalMapper {

    private RentalMapper() {
    }

    public static RentalResponse toResponse(Rental rental) {
        String vehicleDescription = rental.getVehicle().getBrand() + " " + rental.getVehicle().getModel();
        return new RentalResponse(
                rental.getId(),
                rental.getCustomer().getId(),
                rental.getCustomer().getFullName(),
                rental.getVehicle().getId(),
                vehicleDescription,
                rental.getVehicle().getPlate(),
                rental.getEmployee().getEmployeeNumber(),
                rental.getStartDate(),
                rental.getEndDate(),
                rental.getDailyRate(),
                rental.getEstimatedTotal(),
                rental.getStatus().name(),
                rental.getVehicleStatusStart().name(),
                rental.getReturnDate(),
                rental.getVehicleStatusEnd() != null ? rental.getVehicleStatusEnd().name() : null,
                rental.getFinalTotal(),
                rental.getReturnNotes()
        );
    }
}
