
package com.example.MOVI.DTO.ResponseDTO;

import com.example.MOVI.Enum.EstadoVinculacion;
import java.time.Instant;

public record VinculacionEstudianteResponse(
        Long id,
        String universidad,
        String programaAcademico,
        EstadoVinculacion estado,
        Instant fechaSolicitud
) {
}

