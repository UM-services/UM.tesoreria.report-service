package um.tesoreria.report.hexagonal.contratados.application.service;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.core.env.Environment;

import um.tesoreria.report.hexagonal.contratados.infrastructure.client.ContratadosClient;
import um.tesoreria.report.hexagonal.contratados.infrastructure.client.dto.ContratoDto;
import um.tesoreria.report.hexagonal.contratados.infrastructure.client.dto.ContratoExcluidoDto;
import um.tesoreria.report.hexagonal.contratados.infrastructure.client.dto.ContratoFacturaDto;
import um.tesoreria.report.hexagonal.contratados.infrastructure.client.dto.DomicilioDto;
import um.tesoreria.report.hexagonal.contratados.infrastructure.client.dto.FacultadDto;
import um.tesoreria.report.hexagonal.contratados.infrastructure.client.dto.GeograficaDto;
import um.tesoreria.report.hexagonal.contratados.infrastructure.client.dto.PersonaDto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ContratadosReportServiceTest {

    private static final OffsetDateTime DESDE = OffsetDateTime.parse("2026-12-01T00:00:00Z");
    private static final OffsetDateTime HASTA = OffsetDateTime.parse("2027-02-28T00:00:00Z");

    @TempDir
    Path directorio;

    @Mock
    private Environment environment;

    @Mock
    private ContratadosClient client;

    @InjectMocks
    private ContratadosReportService service;

    private ContratoDto contrato() {
        return new ContratoDto(7L, new BigDecimal("100"), 1, DESDE, 1, null, null, 2, null, DESDE,
                "Profesor contratado", new BigDecimal("1000"), new BigDecimal("1000"), new BigDecimal("1000"),
                HASTA, "mil", new BigDecimal("3000"), "tres mil", 3, "tres", (byte) 1);
    }

    private ContratoFacturaDto factura() {
        return new ContratoFacturaDto(11L, 7L, 4, 0, 123L, DESDE, new BigDecimal("1500"), (byte) 1, (byte) 0,
                null, 0, "");
    }

    private void preparar() {
        when(environment.getProperty("path.reports", "/tmp/")).thenReturn(directorio.toString() + "/");
        when(client.findContrato(7L)).thenReturn(contrato());
        when(client.findPersona(any(), any()))
                .thenReturn(new PersonaDto(1L, new BigDecimal("100"), 1, "Pérez", "Ana", "F",
                        "27123456780", "0720000000000000000000"));
        when(client.findDomicilio(any(), any()))
                .thenReturn(new DomicilioDto(1L, "San Martín", "123", "", "", "261000000", "5500", 1));
        when(client.findFacultad(1)).thenReturn(new FacultadDto(1, "Ingeniería"));
        when(client.findGeografica(2)).thenReturn(new GeograficaDto(2, "Campus"));
        when(client.findComprobante(4)).thenReturn(
                new um.tesoreria.report.hexagonal.contratados.infrastructure.client.dto.ComprobanteDto(4,
                        "Factura A"));
    }

    @Test
    void generaElPdfDelContratoConClausula() throws Exception {
        preparar();

        String archivo = service.generateContrato(7L, 1);

        byte[] contenido = Files.readAllBytes(Path.of(archivo));
        assertThat(contenido).startsWith("%PDF".getBytes());
        assertThat(contenido.length).isGreaterThan(1000);
        Files.deleteIfExists(Path.of(archivo));
    }

    @Test
    void generaElListadoDePendientes() throws Exception {
        preparar();
        when(client.findPendientes(1, 2)).thenReturn(List.of(factura()));

        String archivo = service.generatePendientes(1, 2);

        assertThat(Files.size(Path.of(archivo))).isGreaterThan(1000);
        Files.deleteIfExists(Path.of(archivo));
    }

    @Test
    void generaElListadoDeExcluidos() throws Exception {
        when(environment.getProperty("path.reports", "/tmp/")).thenReturn(directorio.toString() + "/");
        when(client.findExcluidos()).thenReturn(List.of(
                new ContratoExcluidoDto("100.1", new BigDecimal("100"), 1, "Pérez, Ana", new BigDecimal("1500"))));

        String archivo = service.generateExcluidos();

        assertThat(Files.size(Path.of(archivo))).isGreaterThan(800);
        Files.deleteIfExists(Path.of(archivo));
    }

    @Test
    void generaElDetalleDelEnvio() throws Exception {
        preparar();
        when(client.findFacturasByEnvio(any(), any())).thenReturn(List.of(factura()));

        String archivo = service.generateEnvio(DESDE, 1);

        assertThat(Files.size(Path.of(archivo))).isGreaterThan(800);
        Files.deleteIfExists(Path.of(archivo));
    }
}
