package com.enroque.convocatoria.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CrearConvocatoriaRequest(
        @NotBlank(message = "es obligatorio") @Size(max = 255, message = "es demasiado largo") String nombre,
        @NotNull(message = "es obligatoria") LocalDateTime fechaCierre) {
}
