package com.axity.rentavehiculos.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ErrorResponse(
        int status,
        String message,
        List<String> details,
        LocalDateTime timestamp
) {
}
