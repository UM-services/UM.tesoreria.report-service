package um.tesoreria.report.hexagonal.chequeras.infrastructure.pdf;

import org.junit.jupiter.api.Test;
import org.openpdf.text.pdf.PdfReader;
import org.openpdf.text.pdf.parser.PdfTextExtractor;
import um.tesoreria.report.hexagonal.chequeras.domain.model.ConsolidadoEmision;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OpenPdfConsolidadoEmisionPdfGeneratorTest {

    private final OpenPdfConsolidadoEmisionPdfGenerator generator =
            new OpenPdfConsolidadoEmisionPdfGenerator();

    // protects=el PDF muestra título, período, plazo, agrupación por facultad/lectivo/tipo, sede, métricas y total;
    // fails_when=pierde una columna, no agrupa o no totaliza.
    @Test
    void generaElConsolidadoConEncabezadoYTotal() throws IOException {
        PdfReader pdf = render(consolidado());

        String page = new PdfTextExtractor(pdf).getTextFromPage(1);
        assertThat(page)
                .contains("Consolidado de Emisión de Chequeras", "Período: 03/2026", "Plazo: 30 días",
                        "Facultad de Ingeniería", "2026", "Grado", "Sede Central", "Sede Norte",
                        "1,000.00", "300.00", "TOTAL", "Hoja: 1");
        assertThat(pdf.getNumberOfPages()).isEqualTo(1);
    }

    // protects=sin filas el PDF igual se genera y avisa que no hay cuotas; fails_when=rompe con lista vacía.
    @Test
    void generaElPdfSinFilas() throws IOException {
        PdfReader pdf = render(new ConsolidadoEmision(2026, 3, 30, List.of()));

        assertThat(new PdfTextExtractor(pdf).getTextFromPage(1))
                .contains("Sin cuotas para el período y plazo indicados.", "TOTAL");
    }

    private PdfReader render(ConsolidadoEmision consolidado) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        generator.generate(consolidado, out);
        return new PdfReader(out.toByteArray());
    }

    private static ConsolidadoEmision consolidado() {
        return new ConsolidadoEmision(2026, 3, 30, List.of(
                new ConsolidadoEmision.Fila(14, "Facultad de Ingeniería", 1, "2026", 38, "Grado", 1, "Sede Central",
                        3L, new BigDecimal("2200.00"), 1L, new BigDecimal("1000.00")),
                new ConsolidadoEmision.Fila(14, "Facultad de Ingeniería", 1, "2026", 38, "Grado", 2, "Sede Norte",
                        1L, new BigDecimal("300.00"), 1L, new BigDecimal("300.00"))));
    }

}
