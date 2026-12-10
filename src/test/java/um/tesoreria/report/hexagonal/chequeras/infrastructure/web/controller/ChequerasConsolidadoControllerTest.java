package um.tesoreria.report.hexagonal.chequeras.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import um.tesoreria.report.hexagonal.chequeras.application.service.ChequerasReportService;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ChequerasConsolidadoControllerTest {

    private static final String BASE = "/api/tesoreria/report/chequeras/consolidado/2026/3/30";

    // protects=ruta, content type, nombre de descarga y borrado del XLSX temporal; fails_when=cambia la ruta,
    // devuelve otro content type o deja el archivo.
    @Test
    void descargaElXlsxDelConsolidado(@TempDir Path directorio) throws Exception {
        ChequerasReportService service = mock(ChequerasReportService.class);
        Path archivo = archivo(directorio, "consolidado.xlsx", "PK-consolidado");
        when(service.generateConsolidadoEmisionXlsx(2026, 3, 30)).thenReturn(archivo.toString());
        var mvc = MockMvcBuilders.standaloneSetup(new ChequerasReportController(service)).build();

        mvc.perform(get(BASE + "/xlsx"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition",
                        "attachment; filename=consolidado-emision.xlsx"))
                .andExpect(content().contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")))
                .andExpect(content().bytes("PK-consolidado".getBytes(StandardCharsets.US_ASCII)));

        verify(service).generateConsolidadoEmisionXlsx(2026, 3, 30);
        assertThat(archivo).doesNotExist();
    }

    // protects=ruta, content type, nombre de descarga y borrado del PDF temporal; fails_when=cambia la ruta,
    // devuelve otro content type o deja el archivo.
    @Test
    void descargaElPdfDelConsolidado(@TempDir Path directorio) throws Exception {
        ChequerasReportService service = mock(ChequerasReportService.class);
        Path archivo = archivo(directorio, "consolidado.pdf", "%PDF-consolidado");
        when(service.generateConsolidadoEmisionPdf(2026, 3, 30)).thenReturn(archivo.toString());
        var mvc = MockMvcBuilders.standaloneSetup(new ChequerasReportController(service)).build();

        mvc.perform(get(BASE + "/pdf"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition",
                        "attachment; filename=consolidado-emision.pdf"))
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(content().bytes("%PDF-consolidado".getBytes(StandardCharsets.US_ASCII)));

        verify(service).generateConsolidadoEmisionPdf(2026, 3, 30);
        assertThat(archivo).doesNotExist();
    }

    private static Path archivo(Path directorio, String nombre, String contenido) throws Exception {
        Path archivo = directorio.resolve(nombre);
        Files.writeString(archivo, contenido);
        return archivo;
    }

}
