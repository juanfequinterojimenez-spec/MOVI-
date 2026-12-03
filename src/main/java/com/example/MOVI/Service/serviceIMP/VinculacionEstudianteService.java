
package com.example.MOVI.Service.serviceIMP;

import com.example.MOVI.DTO.ResponseDTO.*;
import com.example.MOVI.Entity.SolicitudVinculacion;
import com.example.MOVI.Entity.Usuario;
import com.example.MOVI.Enum.EstadoVinculacion;
import com.example.MOVI.Exception.BusinessRuleException;
import com.example.MOVI.Exception.ResourceNotFoundException;
import com.example.MOVI.Repository.SolicitudVinculacionRepository;
import com.example.MOVI.Repository.usuarioRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VinculacionEstudianteService {

    private final SolicitudVinculacionRepository solicitudes;
    private final usuarioRepository usuarios;

    @Transactional
    public VinculacionEstudianteResponse solicitar(
            Long usuarioId,
            CrearVinculacionEstudianteRequest request
    ) {

        Usuario usuario = usuarios.findById(usuarioId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Usuario no encontrado"
                        )
                );

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new BusinessRuleException(
                    "La cuenta se encuentra deshabilitada"
            );
        }

        if (!Boolean.TRUE.equals(
                usuario.getCorreoVerificado()
        )) {
            throw new BusinessRuleException(
                    "Primero debes verificar tu correo"
            );
        }

        if (request == null ||
                request.universidad() == null ||
                request.programaAcademico() == null ||
                request.universidad().isBlank() ||
                request.programaAcademico().isBlank()) {

            throw new BusinessRuleException(
                    "Completa todos los campos de la solicitud"
            );
        }

        String universidad = request.universidad().trim();
        String programa = request.programaAcademico().trim();

        if (universidad.length() > 150 ||
                programa.length() > 150) {
            throw new BusinessRuleException(
                    "Los datos superan la longitud permitida"
            );
        }

        if (solicitudes.findByUsuario_Id(usuarioId)
                .isPresent()) {

            throw new BusinessRuleException(
                    "Ya tienes una solicitud de vinculación. " +
                            "Consulta su estado antes de enviar otra."
            );
        }

        SolicitudVinculacion solicitud =
                new SolicitudVinculacion();

        solicitud.setUsuario(usuario);
        solicitud.setUniversidad(universidad);
        solicitud.setProgramaAcademico(programa);

        // Nunca recibir la aprobación desde Android.
        solicitud.setEstado(
                EstadoVinculacion.PENDIENTE
        );

        return convertir(
                solicitudes.save(solicitud)
        );
    }

    @Transactional(readOnly = true)
    public VinculacionEstudianteResponse consultar(
            Long usuarioId
    ) {

        SolicitudVinculacion solicitud = solicitudes
                .findByUsuario_Id(usuarioId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Todavía no tienes una solicitud"
                        )
                );

        return convertir(solicitud);
    }

    private VinculacionEstudianteResponse convertir(
            SolicitudVinculacion solicitud
    ) {
        return new VinculacionEstudianteResponse(
                solicitud.getId(),
                solicitud.getUniversidad(),
                solicitud.getProgramaAcademico(),
                solicitud.getEstado(),
                solicitud.getFechaSolicitud()
        );
    }
}

