
package com.example.MOVI.DTO.ResponseDTO;

import java.time.Instant;

public record CuponEmitidoEvent(
        Long canjeId,
        String correoDestino,
        String nombreCupon,
        String codigoCupon,
        Instant fechaVencimiento
) {
}

