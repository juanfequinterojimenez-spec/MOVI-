
package com.example.MOVI.DTO.ResponseDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DecisionVinculacionRequest(

        boolean aprobar,

        @NotBlank
        @Size(max = 500)
        String observacion,

        @Size(max = 150)
        String referenciaVerificacion

) {
}

