package com.nalam.petshop.util;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import com.nalam.petshop.modelo.Comprobante;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Genera el comprobante de un servicio en formato PDF.
 */
public final class ComprobantePDF {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private ComprobantePDF() {
    }

    public static void generar(Comprobante comprobante, Path destino) throws IOException {
        OutputStream salida = Files.newOutputStream(destino);
        Document documento = new Document(PageSize.A5, 36, 36, 36, 36);

        try {
            PdfWriter.getInstance(documento, salida);
            documento.open();

            Font titulo = new Font(Font.HELVETICA, 18, Font.BOLD);
            Font subtitulo = new Font(Font.HELVETICA, 10, Font.NORMAL);
            Font encabezado = new Font(Font.HELVETICA, 12, Font.BOLD);
            Font normal = new Font(Font.HELVETICA, 10, Font.NORMAL);
            Font total = new Font(Font.HELVETICA, 14, Font.BOLD);

            Paragraph marca = new Paragraph("NALAM PET SHOP", titulo);
            marca.setAlignment(Element.ALIGN_CENTER);
            documento.add(marca);

            Paragraph sistema = new Paragraph("Sistema de gestión de servicios", subtitulo);
            sistema.setAlignment(Element.ALIGN_CENTER);
            documento.add(sistema);

            documento.add(new Paragraph(" "));

            Paragraph tipoDocumento = new Paragraph("COMPROBANTE DE SERVICIO", encabezado);
            tipoDocumento.setAlignment(Element.ALIGN_CENTER);
            documento.add(tipoDocumento);

            Paragraph numero = new Paragraph(
                    "No. " + String.format("%06d", comprobante.getIdComprobante()), normal);
            numero.setAlignment(Element.ALIGN_CENTER);
            documento.add(numero);

            documento.add(new Paragraph(" "));
            documento.add(new Paragraph("------------------------------------------------------------", normal));
            documento.add(new Paragraph(" "));

            agregarLinea(documento, "Fecha de emisión:",
                    formatearFecha(comprobante.getFechaEmision()), normal);
            agregarLinea(documento, "Cliente:", valor(comprobante.getNombreCliente()), normal);
            agregarLinea(documento, "Identificación:",
                    valor(comprobante.getIdentificacionCliente()), normal);
            agregarLinea(documento, "Mascota:", valor(comprobante.getNombreMascota()), normal);
            agregarLinea(documento, "Servicio:", valor(comprobante.getNombreServicio()), normal);
            agregarLinea(documento, "Descripción:",
                    valor(comprobante.getDescripcionServicio()), normal);
            agregarLinea(documento, "Fecha del servicio:",
                    formatearFecha(comprobante.getFechaServicio()), normal);
            agregarLinea(documento, "Atendido por:",
                    valor(comprobante.getNombreUsuario()), normal);

            documento.add(new Paragraph(" "));
            documento.add(new Paragraph("------------------------------------------------------------", normal));
            documento.add(new Paragraph(" "));

            Paragraph totalPagado = new Paragraph(
                    "TOTAL PAGADO: " + formatearPrecio(comprobante.getTotalPagado()), total);
            totalPagado.setAlignment(Element.ALIGN_RIGHT);
            documento.add(totalPagado);

            documento.add(new Paragraph(" "));
            Paragraph gracias = new Paragraph("Gracias por su visita.", subtitulo);
            gracias.setAlignment(Element.ALIGN_CENTER);
            documento.add(gracias);

        } catch (DocumentException e) {
            throw new IOException("No se pudo generar el PDF del comprobante", e);
        } finally {
            if (documento.isOpen()) {
                documento.close();
            }
            try {
                salida.close();
            } catch (IOException ignored) {
                // El flujo ya pudo haber sido cerrado por el documento.
            }
        }
    }

    private static void agregarLinea(Document documento, String etiqueta,
                                     String valor, Font fuente) throws DocumentException {
        Paragraph linea = new Paragraph(etiqueta + " " + valor, fuente);
        linea.setAlignment(Element.ALIGN_LEFT);
        documento.add(linea);
    }

    private static String formatearFecha(LocalDateTime fecha) {
        return fecha == null ? "" : FORMATO_FECHA.format(fecha);
    }

    private static String formatearPrecio(BigDecimal valor) {
        if (valor == null) {
            return "$ 0,00";
        }

        DecimalFormat formato = new DecimalFormat(
                "#,##0.00",
                DecimalFormatSymbols.getInstance(Locale.forLanguageTag("es-CO")));
        return "$ " + formato.format(valor);
    }

    private static String valor(String texto) {
        return texto == null ? "" : texto;
    }
}
