
package com.example.MOVI.Service.serviceIMP;

import com.example.MOVI.DTO.ResponseDTO.ComprobanteCanjeCreadoEvent;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.logging.Level;
import java.util.logging.Logger;

@Component
@RequiredArgsConstructor
public class ComprobanteCanjeListener {

    private static final Logger log =
            Logger.getLogger(
                    ComprobanteCanjeListener.class.getName()
            );

    private final EmailService emailService;

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void enviarComprobante(
            ComprobanteCanjeCreadoEvent evento
    ) {

        try {

            emailService.enviarComprobanteCanje(
                    evento.comprobante()
            );

            log.info(
                    "MOVI_CUPON: Solicitud de envío procesada"
            );

        } catch (Exception e) {

            log.log(
                    Level.SEVERE,
                    "MOVI_CUPON: Falló el procesamiento del correo",
                    e
            );
        }
    }
}

