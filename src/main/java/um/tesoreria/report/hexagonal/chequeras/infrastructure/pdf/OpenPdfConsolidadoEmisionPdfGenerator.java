package um.tesoreria.report.hexagonal.chequeras.infrastructure.pdf;

import org.openpdf.text.Document;
import org.openpdf.text.Element;
import org.openpdf.text.Font;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Phrase;
import org.openpdf.text.pdf.ColumnText;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfPageEventHelper;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;
import um.tesoreria.report.hexagonal.chequeras.domain.model.ConsolidadoEmision;
import um.tesoreria.report.hexagonal.chequeras.domain.ports.out.ConsolidadoEmisionPdfGenerator;

import java.awt.Color;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Dibuja el PDF del "Consolidado de Emisión de Chequeras" con OpenPDF.
 *
 * <p>Replica la lectura del Crystal: período y plazo en el encabezado, filas
 * agrupadas por facultad, lectivo y tipo, detalle por sede, y total general.</p>
 */
@Component
public class OpenPdfConsolidadoEmisionPdfGenerator implements ConsolidadoEmisionPdfGenerator {

    private static final Color COLOR_ACENTO = new Color(30, 58, 95);
    private static final Color COLOR_LINEA = new Color(210, 210, 215);
    private static final Color COLOR_FILA_ALTERNA = new Color(247, 247, 250);
    private static final Color COLOR_BLANCO = Color.WHITE;

    private static final String[] ENCABEZADOS = {"Facultad", "Lectivo", "Tipo", "Sede", "Emit", "Total Emit", "Cobr",
            "Total Cobr"};
    private static final float[] ANCHOS = {3.2f, 2.0f, 2.2f, 2.0f, 1.1f, 1.6f, 1.1f, 1.6f};

    @Override
    public void generate(ConsolidadoEmision consolidado, OutputStream out) {
        DecimalFormat importes = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.US));

        Document document = new Document(PageSize.A4.rotate(), 30, 30, 28, 28);
        try {
            PdfWriter writer = PdfWriter.getInstance(document, out);
            writer.setPageEvent(new HojaFooter());
            document.open();

            document.add(new Paragraph("UNIVERSIDAD DE MENDOZA",
                    new Font(Font.HELVETICA, 13, Font.BOLD, COLOR_ACENTO)));
            Paragraph titulo = new Paragraph("Consolidado de Emisión de Chequeras",
                    new Font(Font.HELVETICA, 16, Font.BOLD, COLOR_ACENTO));
            titulo.setSpacingBefore(2);
            document.add(titulo);

            Paragraph periodo = new Paragraph(
                    "Período: " + String.format("%02d/%d", consolidado.mes(), consolidado.anho())
                            + "        Plazo: " + consolidado.plazo() + " días",
                    new Font(Font.HELVETICA, 10, Font.NORMAL, Color.DARK_GRAY));
            periodo.setSpacingBefore(4);
            periodo.setSpacingAfter(10);
            document.add(periodo);

            document.add(tabla(consolidado, importes));
            document.close();
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo dibujar el consolidado de emisión", e);
        }
    }

    private PdfPTable tabla(ConsolidadoEmision consolidado, DecimalFormat importes) {
        PdfPTable table = new PdfPTable(ANCHOS);
        table.setWidthPercentage(100);
        table.setHeaderRows(1);

        for (String encabezado : ENCABEZADOS) {
            PdfPCell cell = new PdfPCell(new Phrase(encabezado,
                    new Font(Font.HELVETICA, 8, Font.BOLD, COLOR_BLANCO)));
            cell.setBackgroundColor(COLOR_ACENTO);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cell.setPadding(5);
            cell.setBorderColor(COLOR_LINEA);
            table.addCell(cell);
        }

        if (consolidado.filas().isEmpty()) {
            PdfPCell vacia = new PdfPCell(new Phrase("Sin cuotas para el período y plazo indicados.",
                    new Font(Font.HELVETICA, 9, Font.NORMAL, Color.DARK_GRAY)));
            vacia.setColspan(ENCABEZADOS.length);
            vacia.setHorizontalAlignment(Element.ALIGN_CENTER);
            vacia.setPadding(8);
            table.addCell(vacia);
        }

        Integer facultadId = null;
        Integer lectivoId = null;
        Integer tipoChequeraId = null;
        int indice = 0;
        for (ConsolidadoEmision.Fila fila : consolidado.filas()) {
            Color fondo = indice++ % 2 == 0 ? COLOR_BLANCO : COLOR_FILA_ALTERNA;
            boolean nuevaFacultad = !igual(facultadId, fila.facultadId());
            boolean nuevoLectivo = nuevaFacultad || !igual(lectivoId, fila.lectivoId());
            boolean nuevoTipo = nuevoLectivo || !igual(tipoChequeraId, fila.tipoChequeraId());

            texto(table, nuevaFacultad ? fila.facultadNombre() : "", Element.ALIGN_LEFT, fondo, false);
            texto(table, nuevoLectivo ? fila.lectivoNombre() : "", Element.ALIGN_LEFT, fondo, false);
            texto(table, nuevoTipo ? fila.tipoChequeraNombre() : "", Element.ALIGN_LEFT, fondo, false);
            texto(table, fila.geograficaNombre(), Element.ALIGN_LEFT, fondo, false);
            entero(table, fila.emitidas(), fondo);
            numero(table, fila.totalEmitido(), importes, fondo);
            entero(table, fila.cobradas(), fondo);
            numero(table, fila.totalCobrado(), importes, fondo);

            facultadId = fila.facultadId();
            lectivoId = fila.lectivoId();
            tipoChequeraId = fila.tipoChequeraId();
        }

        PdfPCell total = new PdfPCell(new Phrase("TOTAL",
                new Font(Font.HELVETICA, 9, Font.BOLD, COLOR_ACENTO)));
        total.setColspan(4);
        total.setHorizontalAlignment(Element.ALIGN_RIGHT);
        total.setPadding(5);
        total.setBorderColor(COLOR_LINEA);
        total.setBackgroundColor(COLOR_FILA_ALTERNA);
        table.addCell(total);
        entero(table, consolidado.totalEmitidas(), COLOR_FILA_ALTERNA, true);
        numero(table, consolidado.totalEmitido(), importes, COLOR_FILA_ALTERNA, true);
        entero(table, consolidado.totalCobradas(), COLOR_FILA_ALTERNA, true);
        numero(table, consolidado.totalCobrado(), importes, COLOR_FILA_ALTERNA, true);

        return table;
    }

    private boolean igual(Integer anterior, Integer actual) {
        return anterior != null && anterior.equals(actual);
    }

    private void texto(PdfPTable table, String valor, int alineacion, Color fondo, boolean negrita) {
        PdfPCell cell = new PdfPCell(new Phrase(valor == null ? "" : valor,
                new Font(Font.HELVETICA, 8, negrita ? Font.BOLD : Font.NORMAL, Color.BLACK)));
        cell.setHorizontalAlignment(alineacion);
        cell.setPadding(4);
        cell.setBorderColor(COLOR_LINEA);
        cell.setBackgroundColor(fondo);
        table.addCell(cell);
    }

    private void entero(PdfPTable table, Long valor, Color fondo) {
        entero(table, valor, fondo, false);
    }

    private void entero(PdfPTable table, Long valor, Color fondo, boolean negrita) {
        PdfPCell cell = new PdfPCell(new Phrase(valor == null ? "0" : valor.toString(),
                new Font(Font.HELVETICA, 8, negrita ? Font.BOLD : Font.NORMAL, Color.BLACK)));
        cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        cell.setPadding(4);
        cell.setBorderColor(COLOR_LINEA);
        cell.setBackgroundColor(fondo);
        table.addCell(cell);
    }

    private void numero(PdfPTable table, BigDecimal valor, DecimalFormat importes, Color fondo) {
        numero(table, valor, importes, fondo, false);
    }

    private void numero(PdfPTable table, BigDecimal valor, DecimalFormat importes, Color fondo, boolean negrita) {
        PdfPCell cell = new PdfPCell(new Phrase(importes.format(valor == null ? BigDecimal.ZERO : valor),
                new Font(Font.HELVETICA, 8, negrita ? Font.BOLD : Font.NORMAL, Color.BLACK)));
        cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        cell.setPadding(4);
        cell.setBorderColor(COLOR_LINEA);
        cell.setBackgroundColor(fondo);
        table.addCell(cell);
    }

    private static final class HojaFooter extends PdfPageEventHelper {

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            ColumnText.showTextAligned(writer.getDirectContent(), Element.ALIGN_RIGHT,
                    new Phrase("Hoja: " + writer.getPageNumber(), new Font(Font.HELVETICA, 8, Font.NORMAL,
                            Color.GRAY)),
                    document.right(), document.bottom() - 10, 0);
        }

    }

}
