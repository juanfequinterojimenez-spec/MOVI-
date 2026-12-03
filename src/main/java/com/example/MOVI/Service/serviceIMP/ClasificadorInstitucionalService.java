
package com.example.MOVI.Service.serviceIMP;

import com.example.MOVI.DTO.ResponseDTO.ResultadoVinculacion;
import com.example.MOVI.Enum.TipoVinculacion;

import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class ClasificadorInstitucionalService {

    private static final Map<String, TipoVinculacion> ROLES =
            Map.of(
                    "MOVI_ESTUDIANTE",
                    TipoVinculacion.ESTUDIANTE,

                    "MOVI_DOCENTE",
                    TipoVinculacion.DOCENTE,

                    "MOVI_ADMINISTRATIVO",
                    TipoVinculacion.ADMINISTRATIVO,

                    "MOVI_CONTRATISTA",
                    TipoVinculacion.CONTRATISTA,

                    "MOVI_EGRESADO",
                    TipoVinculacion.EGRESADO
            );

    public ResultadoVinculacion clasificarRolesConfirmados(
            Set<String> roles,
            String fuente,
            boolean autoridadVerificada
    ) {

        if (!autoridadVerificada ||
                roles == null ||
                roles.isEmpty()) {

            return ResultadoVinculacion.sinVerificar();
        }

        Set<TipoVinculacion> encontrados = roles.stream()
                .filter(rol -> rol != null && !rol.isBlank())
                .map(rol -> rol.trim().toUpperCase(Locale.ROOT))
                .map(ROLES::get)
                .filter(tipo -> tipo != null)
                .collect(java.util.stream.Collectors.toSet());

        // Si existen categorías incompatibles o
        // no hay categoría reconocida, no adivinar.
        if (encontrados.size() != 1) {
            return ResultadoVinculacion.sinVerificar();
        }

        TipoVinculacion tipo = encontrados.iterator().next();

        if (fuente == null ||
                !Set.of("MICROSOFT_ENTRA", "GOOGLE_WORKSPACE")
                        .contains(fuente)) {

            return ResultadoVinculacion.sinVerificar();
        }

        return ResultadoVinculacion.confirmada(
                tipo,
                fuente
        );
    }
}

