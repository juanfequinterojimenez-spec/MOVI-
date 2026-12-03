
package com.example.MOVI.Service.serviceIMP;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
public class CuponPdfService {

    private static final Color ROJO =
            new Color(200, 33, 58);

    private static final Color AZUL =
            new Color(43, 45, 91);

    private static final PDType1Font NORMAL =
            new PDType1Font(
                    Standard14Fonts.FontName.HELVETICA
            );

    private static final PDType1Font NEGRITA =
            new PDType1Font(
                    Standard14Fonts.FontName.HELVETICA_BOLD
            );

    public byte[] generar(
            String nombreCupon,
            String codigoCupon,
            Instant fechaVencimiento
    ) {

        if (nombreCupon == null || nombreCupon.isBlank()
                || codigoCupon == null || codigoCupon.isBlank()
                || fechaVencimiento == null) {

            throw new IllegalArgumentException(
                    "Faltan datos del cupón"
            );
        }

        String fecha = DateTimeFormatter
                .ofPattern(
                        "dd 'de' MMMM 'de' yyyy, hh:mm a",
                        new Locale("es", "CO")
                )
                .withZone(
                        ZoneId.of("America/Bogota")
                )
                .format(fechaVencimiento);

        try (
                PDDocument documento = new PDDocument();
                ByteArrayOutputStream salida =
                        new ByteArrayOutputStream()
        ) {

            PDPage pagina = new PDPage(
                    new PDRectangle(420, 520)
            );

            documento.addPage(pagina);

            try (PDPageContentStream contenido =
                         new PDPageContentStream(
                                 documento,
                                 pagina
                         )) {

                // Encabezado rojo MOVI+.
                contenido.setNonStrokingColor(ROJO);
                contenido.addRect(0, 390, 420, 130);
                contenido.fill();

                escribirCentrado(
                        contenido,
                        "MOVI+",
                        32,
                        470,
                        Color.WHITE,
                        NEGRITA
                );

                escribirCentrado(
                        contenido,
                        "CUPON DIGITAL",
                        14,
                        433,
                        Color.WHITE,
                        NEGRITA
                );

                escribirCentrado(
                        contenido,
                        "TU RECOMPENSA",
                        12,
                        355,
                        AZUL,
                        NEGRITA
                );

                // Nombre del cupón.
                // Se ajusta a un máximo de dos líneas.
                escribirNombre(
                        contenido,
                        nombreCupon,
                        310
                );

                escribirCentrado(
                        contenido,
                        "CODIGO DEL CUPON",
                        11,
                        245,
                        AZUL,
                        NORMAL
                );

                escribirCentrado(
                        contenido,
                        codigoCupon,
                        25,
                        210,
                        ROJO,
                        NEGRITA
                );

                escribirCentrado(
                        contenido,
                        "Valido hasta: " + fecha,
                        11,
                        155,
                        AZUL,
                        NEGRITA
                );

                escribirCentrado(
                        contenido,
                        "Presenta este codigo al comercio aliado.",
                        10,
                        105,
                        AZUL,
                        NORMAL
                );

                escribirCentrado(
                        contenido,
                        "Consulta las condiciones en MOVI+.",
                        10,
                        83,
                        AZUL,
                        NORMAL
                );

                escribirCentrado(
                        contenido,
                        "MOVI+ | Beneficios y recompensas",
                        9,
                        35,
                        Color.GRAY,
                        NORMAL
                );
            }

            documento.save(salida);

            return salida.toByteArray();

        } catch (IOException e) {

            throw new IllegalStateException(
                    "No se pudo generar el PDF del cupón",
                    e
            );
        }
    }

    private void escribirNombre(
            PDPageContentStream contenido,
            String nombre,
            float y
    ) throws IOException {

        String restante = limpiarTexto(nombre);
        int lineas = 0;

        while (!restante.isBlank() && lineas < 2) {

            String linea = restante;

            while (linea.length() > 1 &&
                    NEGRITA.getStringWidth(linea) / 1000f * 16
                            > 370) {

                int espacio = linea.lastIndexOf(' ');

                if (espacio > 0) {
                    linea = linea.substring(0, espacio);
                } else {
                    linea = linea.substring(
                            0,
                            linea.length() - 1
                    );
                }
            }

            if (lineas == 1 &&
                    !linea.equals(restante) &&
                    linea.length() > 3) {

                linea = linea.substring(
                        0,
                        linea.length() - 3
                ) + "...";
            }

            escribirCentrado(
                    contenido,
                    linea,
                    16,
                    y - (lineas * 21),
                    AZUL,
                    NEGRITA
            );

            restante = restante
                    .substring(
                            Math.min(linea.replace("...", "").length(),
                                    restante.length())
                    )
                    .trim();

            lineas++;
        }
    }

    private void escribirCentrado(
            PDPageContentStream contenido,
            String texto,
            float tamano,
            float y,
            Color color,
            PDType1Font fuente
    ) throws IOException {

        String seguro = limpiarTexto(texto);

        float ancho = fuente.getStringWidth(seguro)
                / 1000f * tamano;

        float x = (420 - ancho) / 2f;

        contenido.beginText();
        contenido.setNonStrokingColor(color);
        contenido.setFont(fuente, tamano);
        contenido.newLineAtOffset(Math.max(16, x), y);
        contenido.showText(seguro);
        contenido.endText();
    }

    private String limpiarTexto(String texto) {

        return java.text.Normalizer.normalize(
                        texto,
                        java.text.Normalizer.Form.NFD
                )
                .replaceAll("\\p{M}", "")
                .replaceAll("[^\\x20-\\x7E]", "");
    }
}
