
package com.example.MOVI.Service.serviceIMP;

import com.example.MOVI.Config.JwtService;
import com.example.MOVI.DTO.ResponseDTO.authResponse;
import com.example.MOVI.DTO.ResponseDTO.usuarioResponseDTO;
import com.example.MOVI.Entity.DesafioOAuth;
import com.example.MOVI.Entity.Usuario;
import com.example.MOVI.Exception.BusinessRuleException;
import com.example.MOVI.Repository.DesafioOAuthRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class OAuth2DesafioService {

    private static final int DURACION_SEGUNDOS = 600;
    private static final SecureRandom RANDOM =
            new SecureRandom();

    private final DesafioOAuthRepository desafios;
    private final VerificacionCorreoService verificacionCorreoService;
    private final JwtService jwtService;

    @Transactional
    public String crear(Usuario usuario) {

        if (usuario == null || usuario.getId() == null) {
            throw new BusinessRuleException(
                    "No fue posible crear la verificación OAuth"
            );
        }

        byte[] aleatorio = new byte[32];
        RANDOM.nextBytes(aleatorio);

        String token = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(aleatorio);

        DesafioOAuth desafio = new DesafioOAuth();

        desafio.setUsuario(usuario);
        desafio.setTokenHash(calcularHash(token));
        desafio.setExpiraEn(
                Instant.now().plusSeconds(DURACION_SEGUNDOS)
        );

        desafios.save(desafio);

        return token;
    }

    @Transactional(
            noRollbackFor = BusinessRuleException.class
    )
    public authResponse completar(
            String challenge,
            String codigo
    ) {

        DesafioOAuth desafio = buscarVigente(challenge);

        if (codigo == null ||
                !codigo.matches("\\d{6}")) {

            throw new BusinessRuleException(
                    "El código debe tener seis dígitos"
            );
        }

        Usuario usuario = desafio.getUsuario();

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new BusinessRuleException(
                    "Esta cuenta está deshabilitada"
            );
        }

        if (Boolean.TRUE.equals(
                usuario.getCorreoVerificado()
        )) {
            throw new BusinessRuleException(
                    "Esta verificación ya fue completada"
            );
        }

        // Verifica el OTP, respeta el límite de
        // intentos y marca el correo como verificado.
        Usuario verificado = verificacionCorreoService.verificar(
                usuario.getEmail(),
                codigo
        );

        // Consumir el desafío: no puede reutilizarse.
        desafios.delete(desafio);
        desafios.flush();

        String jwt = jwtService.generarToken(verificado);

        return new authResponse(
                jwt,
                usuarioResponseDTO.desde(verificado)
        );
    }

    @Transactional(
            noRollbackFor = BusinessRuleException.class
    )
    public void reenviar(String challenge) {

        DesafioOAuth desafio = buscarVigente(challenge);

        Usuario usuario = desafio.getUsuario();

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new BusinessRuleException(
                    "Esta cuenta está deshabilitada"
            );
        }

        if (Boolean.TRUE.equals(
                usuario.getCorreoVerificado()
        )) {
            throw new BusinessRuleException(
                    "Esta cuenta ya fue verificada"
            );
        }

        verificacionCorreoService.reenviar(
                usuario.getEmail()
        );
    }

    private DesafioOAuth buscarVigente(
            String challenge
    ) {

        if (challenge == null ||
                !challenge.matches("[A-Za-z0-9_-]{43}")) {

            throw new BusinessRuleException(
                    "Verificación OAuth inválida o vencida"
            );
        }

        DesafioOAuth desafio = desafios
                .buscarParaVerificar(calcularHash(challenge))
                .orElseThrow(() ->
                        new BusinessRuleException(
                                "Verificación OAuth inválida o vencida"
                        )
                );

        if (!Instant.now().isBefore(
                desafio.getExpiraEn()
        )) {
            throw new BusinessRuleException(
                    "La verificación venció. Inicia sesión nuevamente"
            );
        }

        return desafio;
    }

    private String calcularHash(String valor) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] resultado = digest.digest(
                    valor.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(resultado);

        } catch (NoSuchAlgorithmException e) {

            throw new IllegalStateException(
                    "No está disponible SHA-256",
                    e
            );
        }
    }
}

