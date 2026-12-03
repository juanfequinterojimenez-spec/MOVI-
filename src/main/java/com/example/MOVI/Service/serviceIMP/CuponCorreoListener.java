
package com.example.MOVI.Service.serviceIMP;

import com.example.MOVI.DTO.ResponseDTO.CuponEmitidoEvent;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.logging.Logger;

@Component
@RequiredArgsConstructor
public class CuponCorreoListener {

    private final CuponPdfService cuponPdfService;

    private static final Logger log =
            Logger.getLogger(
                    CuponCorreoListener.class.getName()
            );

    private final CorreoService correoService;


    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void enviarCorreo(
            CuponEmitidoEvent evento
    ) {

        try {

            // 1. Generar el PDF con los datos reales.
            byte[] pdf = cuponPdfService.generar(
                    evento.nombreCupon(),
                    evento.codigoCupon(),
                    evento.fechaVencimiento()
            );

            // 2. Enviar un solo correo con PDF adjunto.
            correoService.enviarCupon(
                    evento.correoDestino(),
                    evento.nombreCupon(),
                    evento.codigoCupon(),
                    evento.fechaVencimiento(),
                    pdf
            );

            log.info(
                    "MOVI_CUPON: Correo con PDF aceptado por Brevo. " +
                            "Canje ID: " + evento.canjeId()
            );

        } catch (Exception e) {

            // No alterar el canje que ya fue confirmado.
            log.severe(
                    "MOVI_CUPON: No se pudo enviar el PDF. " +
                            "Canje ID: " + evento.canjeId()
            );
        }
    }
}

