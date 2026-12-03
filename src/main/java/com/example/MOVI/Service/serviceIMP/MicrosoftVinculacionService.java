
package com.example.MOVI.Service.serviceIMP;

import com.example.MOVI.DTO.ResponseDTO.ResultadoVinculacion;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class MicrosoftVinculacionService {

    private final ClasificadorInstitucionalService clasificador;

    // IDs de tenants autorizados por convenio.
    @Value("${movi.instituciones.microsoft.tenants:}")
    private String tenantsPermitidos;

    public ResultadoVinculacion clasificar(
            String tenantId,
            Collection<String> roles
    ) {

        if (tenantId == null || tenantId.isBlank()) {
            return ResultadoVinculacion.sinVerificar();
        }

        Set<String> permitidos = new HashSet<>();

        for (String tenant : tenantsPermitidos.split(",")) {
            if (!tenant.isBlank()) {
                permitidos.add(tenant.trim());
            }
        }

        if (!permitidos.contains(tenantId)) {
            return ResultadoVinculacion.sinVerificar();
        }

        return clasificador.clasificarRolesConfirmados(
                roles == null ? Set.of() : new HashSet<>(roles),
                "MICROSOFT_ENTRA",
                true
        );
    }
}

