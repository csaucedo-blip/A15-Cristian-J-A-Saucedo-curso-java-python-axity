package com.axity.rentavehiculos.dto;

import com.axity.rentavehiculos.entity.VehicleStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Datos para registrar la devolucion.
 * vehicleStatus: DISPONIBLE si el auto esta bien,
 * EN_MANTENIMIENTO si regreso con fallas.
 */
public record ReturnRequest(
        @NotNull(message = "La fecha de devolucion es obligatoria")
        LocalDate returnDate,

        @NotNull(message = "El estado del vehiculo es obligatorio")
        VehicleStatus vehicleStatus,

        @Size(max = 300, message = "Las observaciones no pueden tener mas de 300 caracteres")
        String notes
) {
}
