package com.axity.rentavehiculos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CustomerRequest(
        @NotBlank(message = "El nombre completo es obligatorio")
        @Size(max = 150, message = "El nombre no puede tener mas de 150 caracteres")
        String fullName,

        @NotBlank(message = "La direccion es obligatoria")
        @Size(max = 250, message = "La direccion no puede tener mas de 250 caracteres")
        String address,

        @NotNull(message = "La fecha de nacimiento es obligatoria")
        @Past(message = "La fecha de nacimiento debe ser una fecha pasada")
        LocalDate birthDate,

        @NotBlank(message = "El telefono es obligatorio")
        @Pattern(regexp = "\\d{10}", message = "El telefono debe tener 10 digitos")
        String phone
) {
}
