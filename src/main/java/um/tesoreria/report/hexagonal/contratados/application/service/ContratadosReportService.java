package um.tesoreria.report.hexagonal.contratados.application.service;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.openpdf.text.Document;
import org.openpdf.text.Element;
import org.openpdf.text.Font;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Rectangle;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import um.tesoreria.report.hexagonal.contratados.infrastructure.client.ContratadosClient;
import um.tesoreria.report.hexagonal.contratados.infrastructure.client.dto.ContratoDto;
import um.tesoreria.report.hexagonal.contratados.infrastructure.client.dto.ContratoExcluidoDto;
import um.tesoreria.report.hexagonal.contratados.infrastructure.client.dto.ContratoFacturaDto;
import um.tesoreria.report.hexagonal.contratados.infrastructure.client.dto.DomicilioDto;
import um.tesoreria.report.hexagonal.contratados.infrastructure.client.dto.PersonaDto;

/**
 * Reportes de contratados:
 * <ul>
 *   <li>Contrato individual (datos, canon en letras y cláusula opcional).</li>
 *   <li>Facturas pendientes por facultad y sede.</li>
 *   <li>Personas excluidas de acreditación.</li>
 *   <li>Detalle de un envío acreditado.</li>
 * </ul>
 *
 * <p>
 * El texto legal del contrato no está en el código: la plantilla Crystal
 * ({@code rptContrato.rpt}) lo guarda comprimido. Este reporte emite la <b>constancia de
 * datos</b> del contrato (la que se imprime desde la pantalla) y queda pendiente transcribir
 * el cuerpo legal desde la plantilla institucional.
 * </p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ContratadosReportService {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DecimalFormat IMPORTE = new DecimalFormat("#,##0.00",
            DecimalFormatSymbols.getInstance(new Locale("es", "AR")));
    private static final Font TITULO = new Font(Font.HELVETICA, 14, Font.BOLD);
    private static final Font SUBTITULO = new Font(Font.HELVETICA, 11, Font.BOLD);
    private static final Font NORMAL = new Font(Font.HELVETICA, 9, Font.NORMAL);
    private static final Font ETIQUETA = new Font(Font.HELVETICA, 9, Font.BOLD);

    private final Environment environment;
    private final ContratadosClient client;

    public String generateContrato(Long contratoId, Integer clausula) {
        ContratoDto contrato = client.findContrato(contratoId);
        PersonaDto persona = client.findPersona(contrato.personaId(), contrato.documentoId());
        DomicilioDto domicilio = buscarDomicilio(contrato);
        String facultad = nombreFacultad(contrato.facultadId());
        String sede = nombreSede(contrato.geograficaId());

        String filename = archivo("contrato." + contratoId);
        try (OutputStream out = new BufferedOutputStream(new FileOutputStream(filename))) {
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, out);
            document.setMargins(50, 40, 50, 40);
            document.open();

            document.add(titulo("UNIVERSIDAD DE MENDOZA"));
            document.add(titulo("CONTRATO DE LOCACIÓN DE SERVICIOS"));
            document.add(parrafo("Contrato N.º " + contrato.contratoId(), SUBTITULO, Element.ALIGN_CENTER));
            document.add(new Paragraph(" ", NORMAL));

            document.add(tablaDatos(contrato, persona, domicilio, facultad, sede));

            document.add(new Paragraph(" ", NORMAL));
            document.add(parrafo(
                    "El canon mensual asciende a $" + importe(contrato.canonMensual()) + " ("
                            + texto(contrato.canonMensualLetras()) + "), por "
                            + contrato.meses() + " (" + texto(contrato.mesesLetras())
                            + ") meses, con un total de $" + importe(contrato.canonTotal()) + " ("
                            + texto(contrato.canonTotalLetras()) + ").",
                    NORMAL, Element.ALIGN_JUSTIFIED));

            if (clausula != null && clausula == 1) {
                document.add(new Paragraph(" ", NORMAL));
                document.add(parrafo("CLÁUSULA ADICIONAL", SUBTITULO, Element.ALIGN_LEFT));
                document.add(parrafo(
                        "El presente contrato se celebra con la cláusula adicional acordada entre las partes.",
                        NORMAL, Element.ALIGN_JUSTIFIED));
            }

            document.add(new Paragraph(" ", NORMAL));
            document.add(new Paragraph(" ", NORMAL));
            document.add(tablaFirmas());
            document.close();
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo generar el contrato " + contratoId, e);
        }
        return filename;
    }

    public String generatePendientes(Integer facultadId, Integer geograficaId) {
        List<ContratoFacturaDto> facturas = client.findPendientes(facultadId, geograficaId);
        Map<Long, ContratoDto> contratos = new HashMap<>();
        Map<String, PersonaDto> personas = new HashMap<>();
        Map<Integer, String> comprobantes = new HashMap<>();

        String filename = archivo("contratados-pendientes." + facultadId + "." + geograficaId);
        try (OutputStream out = new BufferedOutputStream(new FileOutputStream(filename))) {
            Document document = new Document(PageSize.A4.rotate());
            PdfWriter.getInstance(document, out);
            document.setMargins(30, 25, 30, 25);
            document.open();

            document.add(titulo("UNIVERSIDAD DE MENDOZA"));
            document.add(titulo("CONTRATADOS — FACTURAS PENDIENTES"));
            document.add(parrafo("Facultad: " + nombreFacultad(facultadId) + " · Sede: "
                    + nombreSede(geograficaId), NORMAL, Element.ALIGN_CENTER));

            PdfPTable table = tabla(new float[] { 0.5f, 3f, 1.2f, 1.2f, 2.2f, 1.4f, 1.2f, 1.4f });
            encabezados(table, "Ord", "Apellido, Nombre", "Desde", "Hasta", "Comprobante", "Fecha",
                    "Importe", "Lugar");
            BigDecimal total = BigDecimal.ZERO;
            int ordinal = 0;
            for (ContratoFacturaDto factura : facturas) {
                ContratoDto contrato = contratos.computeIfAbsent(factura.contratoId(), client::findContrato);
                PersonaDto persona = personas.computeIfAbsent(
                        contrato.personaId() + "|" + contrato.documentoId(),
                        clave -> client.findPersona(contrato.personaId(), contrato.documentoId()));
                String comprobante = comprobantes.computeIfAbsent(factura.comprobanteId(),
                        id -> client.findComprobante(id).descripcion());
                total = total.add(nulo(factura.importe()));
                celda(table, String.valueOf(++ordinal));
                celda(table, texto(persona.apellido()) + ", " + texto(persona.nombre()));
                celda(table, fecha(contrato.desde()));
                celda(table, fecha(contrato.hasta()));
                celda(table, texto(comprobante) + " " + factura.prefijo() + "-" + factura.numerocomprobante());
                celda(table, fecha(factura.fecha()));
                celda(table, importe(factura.importe()));
                celda(table, nombreSede(contrato.geograficaId()));
            }
            document.add(table);
            document.add(parrafo("Total: $" + importe(total), SUBTITULO, Element.ALIGN_RIGHT));
            document.close();
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo generar el listado de pendientes", e);
        }
        return filename;
    }

    public String generateExcluidos() {
        List<ContratoExcluidoDto> excluidos = client.findExcluidos();

        String filename = archivo("contratados-excluidos");
        try (OutputStream out = new BufferedOutputStream(new FileOutputStream(filename))) {
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, out);
            document.setMargins(40, 35, 40, 35);
            document.open();

            document.add(titulo("UNIVERSIDAD DE MENDOZA"));
            document.add(titulo("CONTRATADOS — PERSONAS EXCLUIDAS"));
            document.add(new Paragraph(" ", NORMAL));

            PdfPTable table = tabla(new float[] { 2f, 4f, 1.6f });
            encabezados(table, "Documento", "Apellido, Nombre", "Total pendiente");
            BigDecimal total = BigDecimal.ZERO;
            for (ContratoExcluidoDto excluido : excluidos) {
                total = total.add(nulo(excluido.total()));
                celda(table, excluido.personaId() + " / " + excluido.documentoId());
                celda(table, texto(excluido.apellidonombre()));
                celda(table, importe(excluido.total()));
            }
            document.add(table);
            document.add(parrafo("Total: $" + importe(total), SUBTITULO, Element.ALIGN_RIGHT));
            document.close();
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo generar el listado de excluidos", e);
        }
        return filename;
    }

    public String generateEnvio(OffsetDateTime fecha, Integer envio) {
        List<ContratoFacturaDto> facturas = client.findFacturasByEnvio(fecha, envio);
        Map<Long, ContratoDto> contratos = new HashMap<>();
        Map<String, PersonaDto> personas = new HashMap<>();

        String filename = archivo("contratados-envio." + fecha.toLocalDate() + "." + envio);
        try (OutputStream out = new BufferedOutputStream(new FileOutputStream(filename))) {
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, out);
            document.setMargins(40, 35, 40, 35);
            document.open();

            document.add(titulo("UNIVERSIDAD DE MENDOZA"));
            document.add(titulo("CONTRATADOS — ENVÍO ACREDITADO"));
            document.add(parrafo("Acreditación: " + fecha(fecha) + " · Envío: " + envio, NORMAL,
                    Element.ALIGN_CENTER));

            PdfPTable table = tabla(new float[] { 0.5f, 3f, 3.5f, 1.5f, 1.5f, 1.6f });
            encabezados(table, "Ord", "Apellido, Nombre", "Comprobante", "Fecha", "Importe", "CBU");
            BigDecimal total = BigDecimal.ZERO;
            int ordinal = 0;
            for (ContratoFacturaDto factura : facturas) {
                ContratoDto contrato = contratos.computeIfAbsent(factura.contratoId(), client::findContrato);
                PersonaDto persona = personas.computeIfAbsent(
                        contrato.personaId() + "|" + contrato.documentoId(),
                        clave -> client.findPersona(contrato.personaId(), contrato.documentoId()));
                total = total.add(nulo(factura.importe()));
                celda(table, String.valueOf(++ordinal));
                celda(table, texto(persona.apellido()) + ", " + texto(persona.nombre()));
                celda(table, factura.prefijo() + "-" + factura.numerocomprobante());
                celda(table, fecha(factura.fecha()));
                celda(table, importe(factura.importe()));
                celda(table, texto(factura.cbu()));
            }
            document.add(table);
            document.add(parrafo("Total acreditado: $" + importe(total), SUBTITULO, Element.ALIGN_RIGHT));
            document.close();
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo generar el detalle del envío", e);
        }
        return filename;
    }

    // ------------------------------------------------------------------ helpers

    private DomicilioDto buscarDomicilio(ContratoDto contrato) {
        try {
            return client.findDomicilio(contrato.personaId(), contrato.documentoId());
        } catch (RuntimeException e) {
            log.debug("Contrato {} sin domicilio: {}", contrato.contratoId(), e.getMessage());
            return null;
        }
    }

    private String nombreFacultad(Integer facultadId) {
        try {
            return client.findFacultad(facultadId).nombre();
        } catch (RuntimeException e) {
            return "";
        }
    }

    private String nombreSede(Integer geograficaId) {
        try {
            return client.findGeografica(geograficaId).nombre();
        } catch (RuntimeException e) {
            return "";
        }
    }

    private PdfPTable tablaDatos(ContratoDto contrato, PersonaDto persona, DomicilioDto domicilio,
            String facultad, String sede) {
        PdfPTable table = new PdfPTable(new float[] { 1.4f, 3f, 1.4f, 3f });
        table.setWidthPercentage(100);
        filaDato(table, "Contratado", texto(persona.apellido()) + ", " + texto(persona.nombre()));
        filaDato(table, "Documento", persona.personaId() + " / " + persona.documentoId());
        filaDato(table, "CUIT", texto(persona.cuit()));
        filaDato(table, "Domicilio", domicilio == null ? "—"
                : texto(domicilio.calle()) + " " + texto(domicilio.puerta())
                        + (domicilio.piso() == null || domicilio.piso().isBlank() ? "" : " · Piso " + domicilio.piso())
                        + (domicilio.dpto() == null || domicilio.dpto().isBlank() ? "" : " · Dpto " + domicilio.dpto()));
        filaDato(table, "Unidad académica", facultad);
        filaDato(table, "Sede", sede);
        filaDato(table, "Cargo", texto(contrato.cargo()));
        filaDato(table, "Vigencia", fecha(contrato.desde()) + " – " + fecha(contrato.hasta()));
        filaDato(table, "Meses", String.valueOf(contrato.meses()));
        filaDato(table, "Primer vencimiento", fecha(contrato.primerVencimiento()));
        filaDato(table, "Canon mensual", "$ " + importe(contrato.canonMensual()));
        filaDato(table, "Canon total", "$ " + importe(contrato.canonTotal()));
        return table;
    }

    private PdfPTable tablaFirmas() {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingBefore(30);
        PdfPCell izquierda = new PdfPCell(new Paragraph(
                "\n\n______________________________\nPor la Universidad de Mendoza", NORMAL));
        izquierda.setBorder(Rectangle.NO_BORDER);
        izquierda.setHorizontalAlignment(Element.ALIGN_CENTER);
        PdfPCell derecha = new PdfPCell(new Paragraph(
                "\n\n______________________________\nPor el Contratado", NORMAL));
        derecha.setBorder(Rectangle.NO_BORDER);
        derecha.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(izquierda);
        table.addCell(derecha);
        return table;
    }

    private void filaDato(PdfPTable table, String etiqueta, String valor) {
        PdfPCell celdaEtiqueta = new PdfPCell(new Paragraph(etiqueta, ETIQUETA));
        celdaEtiqueta.setBorder(Rectangle.BOTTOM);
        celdaEtiqueta.setPadding(4);
        table.addCell(celdaEtiqueta);
        PdfPCell celdaValor = new PdfPCell(new Paragraph(valor, NORMAL));
        celdaValor.setBorder(Rectangle.BOTTOM);
        celdaValor.setPadding(4);
        table.addCell(celdaValor);
    }

    private PdfPTable tabla(float[] anchos) {
        PdfPTable table = new PdfPTable(anchos);
        table.setWidthPercentage(100);
        table.setSpacingBefore(8);
        return table;
    }

    private void encabezados(PdfPTable table, String... titulos) {
        for (String titulo : titulos) {
            PdfPCell celda = new PdfPCell(new Paragraph(titulo, ETIQUETA));
            celda.setPadding(4);
            celda.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(celda);
        }
        table.setHeaderRows(1);
    }

    private void celda(PdfPTable table, String valor) {
        PdfPCell celda = new PdfPCell(new Paragraph(valor, NORMAL));
        celda.setPadding(3);
        table.addCell(celda);
    }

    private Paragraph titulo(String texto) {
        Paragraph paragraph = new Paragraph(texto, TITULO);
        paragraph.setAlignment(Element.ALIGN_CENTER);
        return paragraph;
    }

    private Paragraph parrafo(String texto, Font fuente, int alineacion) {
        Paragraph paragraph = new Paragraph(texto, fuente);
        paragraph.setAlignment(alineacion);
        return paragraph;
    }

    private String archivo(String nombre) {
        String path = environment.getProperty("path.reports", "/tmp/");
        return path + nombre + "." + System.nanoTime() + ".pdf";
    }

    private static BigDecimal nulo(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }

    private static String importe(BigDecimal valor) {
        return IMPORTE.format(nulo(valor));
    }

    private static String fecha(OffsetDateTime valor) {
        return valor == null ? "—" : FECHA.format(valor);
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor;
    }
}
