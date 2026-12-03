
package com.example.MOVI.Service.serviceIMP;

import com.example.MOVI.DTO.ResponseDTO.ResultadoVinculacion;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class GoogleWorkspaceVinculacionService {

    private final ClasificadorInstitucionalService clasificador;

    public ResultadoVinculacion clasificarResultadoDirectorio(
            boolean directorioAutorizado,
            Set<String> gruposInstitucionalesConfirmados
    ) {

        return clasificador.clasificarRolesConfirmados(
                gruposInstitucionalesConfirmados,
                "GOOGLE_WORKSPACE",
                directorioAutorizado
        );
    }
}

