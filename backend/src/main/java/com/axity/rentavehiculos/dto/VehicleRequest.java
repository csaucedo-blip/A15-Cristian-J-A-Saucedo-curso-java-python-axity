package com.axity.rentavehiculos.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Datos para crear o editar un vehiculo.
 * Si no se manda dailyRate se usa la tarifa base de la categoria.
 */
public record VehicleRequest(
        @NotBlank(message = "La placa es obligatoria")
        @Size(max = 10, message = "La placa no puede tener mas de 10 caracteres")
        String plate,

        @NotBlank(message = "La marca es obligatoria")
        String brand,

        @NotBlank(message = "El modelo es obligatorio")
        String model,

        @NotNull(message = "El año es obligatorio")
        @Min(value = 1990, message = "El año debe ser mayor o igual a 1990")
        @Max(value = 2100, message = "El año no es valido")
        Integer year,

        @NotBlank(message = "El color es obligatorio")
        String color,

        @DecimalMin(value = "1.0", message = "La tarifa diaria debe ser mayor a 0")
        BigDecimal dailyRate,

        @NotNull(message = "La categoria es obligatoria")
        Long categoryId
) {
}
