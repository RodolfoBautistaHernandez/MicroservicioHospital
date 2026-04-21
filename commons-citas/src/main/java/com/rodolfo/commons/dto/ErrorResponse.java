package com.rodolfo.commons.dto;

public record ErrorResponse(
        int codigo,
        String mensaje
) {
}
