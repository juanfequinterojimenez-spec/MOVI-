package com.example.MOVI.Service.serviceIMP;

import com.example.MOVI.DTO.ResponseDTO.ComprobanteEmailDTO;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final ComprobantePdfService pdfService;
    private final QrGeneratorService qrGeneratorService;
    private final JsonMapper jsonMapper;

    private final HttpClient httpClient =
            HttpClient.newHttpClient();

    @Value("${BREVO_API_KEY}")
    private String apiKey;

    @Value("${BREVO_SENDER_EMAIL}")
    private String correoRemitente;

    @Value("${BREVO_SENDER_NAME:MOVI+}")
    private String nombreRemitente;

    private static final String BREVO_URL =
            "https://api.brevo.com/v3/smtp/email";

    // ==========================================
    // ENVIAR COMPROBANTE DE CANJE
    // ==========================================

    @Async
    public void enviarComprobanteCanje(
            ComprobanteEmailDTO datos
    ) {

        try {

            // 1. Generar código QR
            byte[] qrBytes =
                    qrGeneratorService.generarQrPng(
                            datos.codigoComprobante(),
                            220,
                            220
                    );

            // 2. Generar comprobante PDF
            byte[] pdfBytes =
                    pdfService.generarComprobanteCanje(
                            datos
                    );



// 1. Fecha de vencimiento
            String vencimientoTexto =
                    datos.fechaVencimiento() != null
                            ? datos.fechaVencimiento().format(
                            DateTimeFormatter.ofPattern(
                                    "dd/MM/yyyy HH:mm"
                            )
                    )
                            : "Sin fecha límite";

// 2. Estado del cupón
            boolean cuponVigente =
                    "VIGENTE".equalsIgnoreCase(datos.estado());

// 3. Título del correo
            String tituloCorreo = cuponVigente
                    ? "¡Tu cupón está disponible!"
                    : "¡Redención realizada!";

// 4. Mensaje correspondiente
            String mensajeCorreo = cuponVigente
                    ? "Presenta tu código QR o el PDF en el comercio aliado "
                      + "antes del vencimiento."
                    : "Tu redención ya fue realizada. Este comprobante "
                      + "no puede utilizarse nuevamente.";

// 5. Etiqueta de fecha
            String etiquetaFecha = cuponVigente
                    ? "Este cupón es válido hasta:"
                    : "Fecha registrada de vencimiento:";

// 6. Asunto
            String asuntoCorreo = cuponVigente
                    ? "MOVI+ | Tu cupón: " + datos.tituloRecompensa()
                    : "MOVI+ | Comprobante: " + datos.tituloRecompensa();



            // 4. Proteger el contenido HTML
            String nombre = escapar(
                    datos.nombrePasajero()
            );

            String recompensa = escapar(
                    datos.tituloRecompensa()
            );

            String aliado = escapar(
                    datos.nombreAliado()
            );

            String codigo = escapar(
                    datos.codigoComprobante()
            );

            // 5. Construir correo HTML

            String cuerpoHtml = """
    <!DOCTYPE html>
    <html lang="es">
    <body style="
        margin:0;
        padding:24px;
        background:#f4f5fa;
        font-family:Arial,sans-serif;
        color:#2B2D5B;
    ">

    <div style="
        max-width:520px;
        margin:auto;
        background:#ffffff;
        border-radius:18px;
        overflow:hidden;
    ">

        <div style="
            background:#C8213A;
            padding:25px;
            text-align:center;
            color:white;
        ">
            <h1 style="margin:0;">MOVI+</h1>
            <p>Beneficios y recompensas</p>
        </div>

        <div style="padding:26px;text-align:center;">

            <h2 style="color:#C8213A;">%s</h2>

            <p>Hola, <strong>%s</strong>.</p>

            <p>
                Canjeaste <strong>%s puntos</strong>
                por la siguiente recompensa:
            </p>

            <h2 style="color:#2B2D5B;">%s</h2>

            <p>
                Comercio aliado:
                <strong>%s</strong>
            </p>

            <div style="
                background:#f4f5fa;
                border-radius:12px;
                padding:18px;
                margin:22px 0;
            ">

                <p>Tu código MOVI+ es:</p>

                <h2 style="
                    color:#C8213A;
                    letter-spacing:2px;
                ">%s</h2>

                <p style="font-size:13px;">
                    %s
                    <strong>%s</strong>
                </p>

            </div>

            <p>%s</p>

            <p>
                Encontrarás adjuntos tu
                <strong>cupón en PDF</strong>
                y tu <strong>código QR</strong>.
            </p>

            <hr style="border:1px solid #eeeeee;">

            <p style="
                font-size:12px;
                color:#777777;
            ">
                Gracias por utilizar MOVI+.
            </p>

        </div>
    </div>
    </body>
    </html>
    """.formatted(
                    escapar(tituloCorreo),
                    nombre,
                    datos.puntosGastados(),
                    recompensa,
                    aliado,
                    codigo,
                    escapar(etiquetaFecha),
                    escapar(vencimientoTexto),
                    escapar(mensajeCorreo)
            );


            // 6. Convertir archivos a Base64
            String qrBase64 =
                    Base64.getEncoder()
                            .encodeToString(qrBytes);

            String pdfBase64 =
                    Base64.getEncoder()
                            .encodeToString(pdfBytes);

            // 7. Generar nombre seguro para archivos
            String codigoArchivo =
                    datos.codigoComprobante().replaceAll(
                            "[^a-zA-Z0-9_-]",
                            "_"
                    );

            // 8. Preparar adjuntos
            List<Map<String, String>> adjuntos = List.of(

                    Map.of(
                            "name",
                            "QR_" + codigoArchivo + ".png",
                            "content",
                            qrBase64
                    ),

                    Map.of(
                            "name",
                            "Comprobante_" +
                                    codigoArchivo + ".pdf",
                            "content",
                            pdfBase64
                    )
            );

            // 9. Construir solicitud Brevo
            Map<String, Object> mensaje = Map.of(

                    "sender",
                    Map.of(
                            "name", nombreRemitente,
                            "email", correoRemitente
                    ),

                    "to",
                    List.of(
                            Map.of(
                                    "email",
                                    datos.correoDestino()
                            )
                    ),

                    "subject", asuntoCorreo,

                    "htmlContent",
                    cuerpoHtml,

                    "attachment",
                    adjuntos
            );

            // 10. Convertir solicitud a JSON
            String json =
                    jsonMapper.writeValueAsString(
                            mensaje
                    );

            // 11. Crear solicitud HTTP
            HttpRequest request =
                    HttpRequest.newBuilder()
                            .uri(URI.create(BREVO_URL))
                            .timeout(Duration.ofSeconds(30))
                            .header(
                                    "api-key",
                                    apiKey
                            )
                            .header(
                                    "Content-Type",
                                    "application/json"
                            )
                            .header(
                                    "Accept",
                                    "application/json"
                            )
                            .POST(
                                    HttpRequest.BodyPublishers
                                            .ofString(
                                                    json,
                                                    StandardCharsets.UTF_8
                                            )
                            )
                            .build();

            // 12. Enviar a Brevo
            HttpResponse<String> respuesta =
                    httpClient.send(
                            request,
                            HttpResponse.BodyHandlers
                                    .ofString()
                    );

            // 13. Validar respuesta
            int estado = respuesta.statusCode();

            if (estado >= 200 && estado < 300) {

                log.info(
                        "Brevo aceptó comprobante de canje {} para {}",
                        datos.codigoComprobante(),
                        datos.correoDestino()
                );

            } else {

                log.error(
                        "Brevo rechazó comprobante {}. HTTP {}: {}",
                        datos.codigoComprobante(),
                        estado,
                        respuesta.body()
                );

            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            log.error(
                    "Envío de comprobante interrumpido: {}",
                    datos.codigoComprobante(),
                    e
            );

        } catch (Exception e) {

            log.error(
                    "Error enviando comprobante de canje {}",
                    datos.codigoComprobante(),
                    e
            );
        }
    }

    private String escapar(String valor) {

        if (valor == null) {
            return "";
        }

        return HtmlUtils.htmlEscape(valor);
    }
}

