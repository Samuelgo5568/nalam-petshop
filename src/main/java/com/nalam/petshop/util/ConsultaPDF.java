package com.nalam.petshop.util;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.nalam.petshop.modelo.RegistroHistorial;
import com.nalam.petshop.modelo.ResumenServicio;
import com.nalam.petshop.modelo.TotalesConsulta;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Genera el reporte PDF de consultas e historial.
 */
public final class ConsultaPDF {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private ConsultaPDF() {
    }

    public static void generar(Path destino,
                               String descripcionFiltros,
                               List<RegistroHistorial> historial,
                               List<ResumenServicio> resumen,
                               TotalesConsulta totales) throws IOException {

        OutputStream salida = Files.newOutputStream(destino);
        Document documento = new Document(PageSize.A4.rotate(), 36, 36, 36, 36);

        try {
            PdfWriter.getInstance(documento, salida);
            documento.open();

            Font titulo = new Font(Font.HELVETICA, 18, Font.BOLD);
            Font subtitulo = new Font(Font.HELVETICA, 10, Font.NORMAL);
            Font encabezado = new Font(Font.HELVETICA, 11, Font.BOLD);
            Font normal = new Font(Font.HELVETICA, 8, Font.NORMAL);
            Font negrita = new Font(Font.HELVETICA, 8, Font.BOLD);

            Paragraph marca = new Paragraph("NALAM PET SHOP", titulo);
            marca.setAlignment(Element.ALIGN_CENTER);
            documento.add(marca);

            Paragraph tituloReporte = new Paragraph(
                    "Reporte de consultas e historial", encabezado);
            tituloReporte.setAlignment(Element.ALIGN_CENTER);
            documento.add(tituloReporte);

            Paragraph fecha = new Paragraph(
                    "Generado: " + FORMATO_FECHA.format(LocalDateTime.now()), subtitulo);
            fecha.setAlignment(Element.ALIGN_CENTER);
            documento.add(fecha);

            documento.add(new Paragraph(" "));
            documento.add(new Paragraph("Filtros: " + descripcionFiltros, normal));

            TotalesConsulta t = totales == null ? new TotalesConsulta() : totales;
            documento.add(new Paragraph(
                    "Atenciones: " + t.getAtenciones()
                            + "    |    Comprobantes: " + t.getComprobantes()
                            + "    |    Facturado: " + formatearPrecio(t.getFacturado()),
                    negrita));

            documento.add(new Paragraph(" "));
            documento.add(new Paragraph("Historial de atenciones", encabezado));
            documento.add(new Paragraph(" "));

            PdfPTable tablaHistorial = new PdfPTable(new float[]{1.3f, 2.2f, 1.4f, 2.0f, 1.2f, 1.1f, 1.2f, 1.7f});
            tablaHistorial.setWidthPercentage(100);
            tablaHistorial.setHeaderRows(1);

            agregarEncabezado(tablaHistorial, "Fecha", negrita);
            agregarEncabezado(tablaHistorial, "Cliente", negrita);
            agregarEncabezado(tablaHistorial, "Mascota", negrita);
            agregarEncabezado(tablaHistorial, "Servicio", negrita);
            agregarEncabezado(tablaHistorial, "Precio base", negrita);
            agregarEncabezado(tablaHistorial, "Comprobante", negrita);
            agregarEncabezado(tablaHistorial, "Total pagado", negrita);
            agregarEncabezado(tablaHistorial, "Atendido por", negrita);

            for (RegistroHistorial registro : historial) {
                agregarCelda(tablaHistorial, formatearFecha(registro.getFechaHora()), normal);
                agregarCelda(tablaHistorial, valor(registro.getNombreCliente()), normal);
                agregarCelda(tablaHistorial, valor(registro.getNombreMascota()), normal);
                agregarCelda(tablaHistorial, valor(registro.getNombreServicio()), normal);
                agregarCelda(tablaHistorial, formatearPrecio(registro.getPrecioBase()), normal);
                agregarCelda(tablaHistorial,
                        registro.getIdComprobante() == null
                                ? "Sin comprobante"
                                : "#" + registro.getIdComprobante(), normal);
                agregarCelda(tablaHistorial, formatearPrecio(registro.getTotalPagado()), normal);
                agregarCelda(tablaHistorial, valor(registro.getNombreUsuario()), normal);
            }

            if (historial.isEmpty()) {
                PdfPCell vacio = new PdfPCell(new Phrase("No hay atenciones para los filtros seleccionados.", normal));
                vacio.setColspan(8);
                vacio.setHorizontalAlignment(Element.ALIGN_CENTER);
                vacio.setPadding(8);
                tablaHistorial.addCell(vacio);
            }

            documento.add(tablaHistorial);
            documento.add(new Paragraph(" "));
            documento.add(new Paragraph("Resumen por tipo de servicio", encabezado));
            documento.add(new Paragraph(" "));

            PdfPTable tablaResumen = new PdfPTable(new float[]{3f, 1.2f, 1.5f});
            tablaResumen.setWidthPercentage(60);
            tablaResumen.setHeaderRows(1);

            agregarEncabezado(tablaResumen, "Tipo de servicio", negrita);
            agregarEncabezado(tablaResumen, "Atenciones", negrita);
            agregarEncabezado(tablaResumen, "Total facturado", negrita);

            for (ResumenServicio item : resumen) {
                agregarCelda(tablaResumen, valor(item.getNombreServicio()), normal);
                agregarCelda(tablaResumen, String.valueOf(item.getCantidadAtenciones()), normal);
                agregarCelda(tablaResumen, formatearPrecio(item.getTotalFacturado()), normal);
            }

            if (resumen.isEmpty()) {
                PdfPCell vacio = new PdfPCell(new Phrase("Sin datos para los filtros seleccionados.", normal));
                vacio.setColspan(3);
                vacio.setHorizontalAlignment(Element.ALIGN_CENTER);
                vacio.setPadding(8);
                tablaResumen.addCell(vacio);
            }

            documento.add(tablaResumen);

        } catch (DocumentException e) {
            throw new IOException("No se pudo generar el reporte PDF", e);
        } finally {
            if (documento.isOpen()) {
                documento.close();
            }
            try {
                salida.close();
            } catch (IOException ignored) {
                // El documento pudo cerrar el flujo.
            }
        }
    }

    private static void agregarEncabezado(PdfPTable tabla, String texto, Font fuente) {
        PdfPCell celda = new PdfPCell(new Phrase(texto, fuente));
        celda.setHorizontalAlignment(Element.ALIGN_LEFT);
        celda.setPadding(5);
        tabla.addCell(celda);
    }

    private static void agregarCelda(PdfPTable tabla, String texto, Font fuente) {
        PdfPCell celda = new PdfPCell(new Phrase(texto, fuente));
        celda.setHorizontalAlignment(Element.ALIGN_LEFT);
        celda.setPadding(4);
        tabla.addCell(celda);
    }

    private static String formatearFecha(LocalDateTime fecha) {
        return fecha == null ? "" : FORMATO_FECHA.format(fecha);
    }

    private static String formatearPrecio(BigDecimal valor) {
        if (valor == null) {
            return "-";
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
