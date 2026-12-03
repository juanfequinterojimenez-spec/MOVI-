
package com.example.MOVI.DTO.ResponseDTO;

import com.example.MOVI.Enum.TipoVinculacion;

public record ResultadoVinculacion(
        TipoVinculacion tipo,
        boolean verificada,
        String fuente
) {

    public static ResultadoVinculacion sinVerificar() {
        return new ResultadoVinculacion(
                TipoVinculacion.SIN_VINCULACION,
                false,
                "NINGUNA"
        );
    }

    public static ResultadoVinculacion confirmada(
            TipoVinculacion tipo,
            String fuente
    ) {
        return new ResultadoVinculacion(
                tipo,
                true,
                fuente
        );
    }
}

