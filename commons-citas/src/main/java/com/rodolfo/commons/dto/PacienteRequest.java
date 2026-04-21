package com.rodolfo.commons.dto;


import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record PacienteRequest(

        @NotBlank(message = "El nombre es requerido")
        @Size(min = 1, max = 50, message = "El nombre debe tener entre 1 y 50 caracteres")
        String nombre,

        @NotBlank(message = "El apellido paterno es requerido")
        @Size(min = 1, max = 50, message = "El apellido paterno debe tener entre 1 y 50 caracteres")
        String apellidoPaterno,

        @NotBlank(message = "El apellido materno es requerido")
        @Size(min = 1, max = 50, message = "El apellido materno debe tener entre 1 y 50 caracteres")
        String apellidoMaterno,

        @NotNull(message = "La endad es requerida")
        @Positive(message = "La endad debe ser positiva")
        @Max( value = 100, message = "La edad debe tener entre 1 y 100 caracteres")
        Integer edad,

        @NotNull(message = "La peso es requerida")
        @Positive(message = "La peso debe ser positiva")
        @DecimalMin(value = "0.1", message = "El peso debe ser mayor a 0")
        @DecimalMax(value = "200.0", message = "El peso no puede ser mayor a 200 kg")
        BigDecimal peso,

        @NotNull(message = "La estatura es requerida")
        @DecimalMin(value = "1.0", message = "La estatura mínima es 1.0 m")
        @DecimalMax(value = "2.0", message = "La estatura máxima es 2.0 m")
        @Positive(message = "La estatura debe ser positiva")
        BigDecimal estatura,

        @NotBlank(message = "El email es requerido")
        @Size(max = 100, message = "El email no puede exceder 100 caracteres")
        String email,

        @NotBlank(message = "El telefono es requerido")
        @Pattern(regexp = "^[0-9]{10}$", message = "El teléfono debe contener exactamente 10 dígitos numéricos")
        String telefono,

        @NotBlank(message = "La descripcion es requerido")
        @Size(max = 200, message = "La descripcion debe tener entre 5 y 50 caracteres")
        String direccion
) {
}
