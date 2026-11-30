
package com.example.MOVI.DTO.ResponseDTO;

public record OAuth2Resultado(
        boolean requiereVerificacion,
        String correoElectronico,
        authResponse autenticacion
) {

    // El usuario completó la autenticación.
    public static OAuth2Resultado autenticado(
            String correo,
            authResponse respuesta
    ) {
        return new OAuth2Resultado(
                false,
                correo,
                respuesta
        );
    }

    // El usuario debe verificar su correo.
    public static OAuth2Resultado pendiente(
            String correo
    ) {
        return new OAuth2Resultado(
                true,
                correo,
                null
        );
    }
}
