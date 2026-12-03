
package com.example.MOVI.Controller;

import com.example.MOVI.Config.UsuarioAutenticado;
import com.example.MOVI.DTO.ResponseDTO.*;
import com.example.MOVI.Service.serviceIMP.VinculacionEstudianteService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/vinculacion-estudiante")
@RequiredArgsConstructor
public class VinculacionEstudianteController {

    private final VinculacionEstudianteService servicio;

    @PostMapping
    @PreAuthorize("hasRole('PASAJERO')")
    public ResponseEntity<VinculacionEstudianteResponse> solicitar(
            Authentication authentication,
            @Valid @RequestBody
            CrearVinculacionEstudianteRequest request
    ) {

        Long usuarioId = obtenerUsuario(authentication);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(servicio.solicitar(usuarioId, request));
    }

    @GetMapping("/mi-solicitud")
    @PreAuthorize("hasRole('PASAJERO')")
    public ResponseEntity<VinculacionEstudianteResponse> consultar(
            Authentication authentication
    ) {

        Long usuarioId = obtenerUsuario(authentication);

        return ResponseEntity.ok(
                servicio.consultar(usuarioId)
        );
    }

    private Long obtenerUsuario(
            Authentication authentication
    ) {

        if (authentication == null ||
                !(authentication.getDetails()
                        instanceof UsuarioAutenticado usuario)) {

            throw new AccessDeniedException(
                    "No autenticado"
            );
        }

        return usuario.idUsuario();
    }
}

