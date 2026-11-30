package com.example.MOVI.Controller;

import com.example.MOVI.Config.JwtService;
import com.example.MOVI.Config.UsuarioAutenticado;
import com.example.MOVI.DTO.ResponseDTO.*;
import com.example.MOVI.Entity.Usuario;
import com.example.MOVI.Service.serviceIMP.VerificacionCorreoService;
import com.example.MOVI.Service.serviceIMP.authService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.example.MOVI.Repository.IdentidadExternaRepository;
import com.example.MOVI.Repository.usuarioRepository;
import com.example.MOVI.Service.serviceIMP.OAuth2DesafioService;

import java.util.Locale;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final VerificacionCorreoService verificacionCorreoService;
    private final JwtService jwtService;
    private final authService authService;

    private final OAuth2DesafioService oauth2DesafioService;
    private final IdentidadExternaRepository identidades;
    private final usuarioRepository usuarios;


    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<RegistroPendienteResponse> registrar(
            @Parameter(
                    description = "Datos de registro",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE
                    )
            )
            @RequestPart("request")
            @Valid registerRequest request,

            @RequestPart(
                    value = "fotoPerfil",
                    required = false
            )
            MultipartFile fotoDePerfil
    ) {
        RegistroPendienteResponse respuesta =
                authService.registrar(request, fotoDePerfil);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(respuesta);
    }


    @PostMapping("/login")
    public ResponseEntity<authResponse> login(@Valid @RequestBody loginDTO request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/perfil")
    @PreAuthorize("hasAnyRole('PASAJERO','ALIADO','ADMINISTRADOR')")
    public ResponseEntity<usuarioResponseDTO> perfil(Authentication authentication) {
        return ResponseEntity.ok(authService.perfil(usuarioActual(authentication)));
    }

    @PatchMapping(value = "/perfil/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('PASAJERO')")
    public ResponseEntity<usuarioResponseDTO> actualizarFoto(
            Authentication authentication,
            @RequestPart("fotoPerfil") MultipartFile fotoPerfil) {
        return ResponseEntity.ok(authService.actualizarFotoPerfil(usuarioActual(authentication), fotoPerfil));
    }

    private Long usuarioActual(Authentication authentication) {
        if (authentication == null || !(authentication.getDetails() instanceof UsuarioAutenticado usuario)) {
            throw new org.springframework.security.access.AccessDeniedException("No autenticado");
        }
        return usuario.idUsuario();
    }



    @PostMapping("/verificar-codigo")
    public ResponseEntity<authResponse> verificarCodigo(
            @Valid @RequestBody VerificarCorreoRequest request
    ) {

        String correo = request.correoElectronico()
                .trim()
                .toLowerCase(Locale.ROOT);

        Usuario cuenta = usuarios.findByEmail(correo)
                .orElseThrow(() ->
                        new com.example.MOVI.Exception.BusinessRuleException(
                                "Código inválido o vencido"
                        )
                );

        // Impedir que el endpoint de registro normal
        // complete una autenticación Google/Microsoft.
        if (identidades.existsByUsuarioId(
                cuenta.getId()
        )) {
            throw new com.example.MOVI.Exception.BusinessRuleException(
                    "Completa la verificación desde tu inicio de sesión externo"
            );
        }

        Usuario usuario = verificacionCorreoService.verificar(
                correo,
                request.codigo()
        );

        String token = jwtService.generarToken(usuario);

        return ResponseEntity.ok(
                new authResponse(
                        token,
                        usuarioResponseDTO.desde(usuario)
                )
        );
    }


// ==========================================
// COMPLETAR VERIFICACIÓN OAUTH2
// ==========================================

    @PostMapping("/oauth/verificar-codigo")
    public ResponseEntity<authResponse> verificarOAuth(
            @Valid @RequestBody VerificarOAuthRequest request
    ) {

        authResponse respuesta = oauth2DesafioService.completar(
                request.challenge(),
                request.codigo()
        );

        return ResponseEntity.ok(respuesta);
    }


// ==========================================
// REENVIAR OTP DE UNA AUTENTICACIÓN OAUTH2
// ==========================================

    @PostMapping("/oauth/reenviar-codigo")
    public ResponseEntity<Void> reenviarOAuth(
            @Valid @RequestBody ReenviarOAuthRequest request
    ) {

        oauth2DesafioService.reenviar(
                request.challenge()
        );

        return ResponseEntity.noContent().build();
    }



    @PostMapping("/reenviar-codigo")
    public ResponseEntity<Void> reenviarCodigo(
            @Valid @RequestBody ReenviarCodigoRequest request) {

        verificacionCorreoService.reenviar(
                request.correoElectronico()
        );

        return ResponseEntity.noContent().build();
    }

}
