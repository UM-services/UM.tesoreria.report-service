package um.tesoreria.report.hexagonal.contratados.infrastructure.web.controller;

import um.tesoreria.report.configuration.security.RequierePermiso;
import static um.tesoreria.report.util.Tool.generateTemporaryFile;

import java.io.IOException;
import java.time.OffsetDateTime;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import um.tesoreria.report.hexagonal.contratados.application.service.ContratadosReportService;

/** Reportes PDF del módulo Contratados (menú Contratos de prjGestion). */
@RequierePermiso("report.contratados.consultar")
@RestController
@RequestMapping("/api/tesoreria/report/contratados")
@RequiredArgsConstructor
public class ContratadosReportController {

    private final ContratadosReportService service;

    @GetMapping("/contrato/{contratoId}/{clausula}")
    public ResponseEntity<Resource> generateContrato(@PathVariable Long contratoId,
            @PathVariable Integer clausula) throws IOException {
        return generateTemporaryFile(service.generateContrato(contratoId, clausula),
                "contrato-" + contratoId + ".pdf", MediaType.APPLICATION_PDF);
    }

    @GetMapping("/facturas/pendientes/{facultadId}/{geograficaId}")
    public ResponseEntity<Resource> generatePendientes(@PathVariable Integer facultadId,
            @PathVariable Integer geograficaId) throws IOException {
        return generateTemporaryFile(service.generatePendientes(facultadId, geograficaId),
                "contratados-pendientes.pdf", MediaType.APPLICATION_PDF);
    }

    @GetMapping("/excluidos")
    public ResponseEntity<Resource> generateExcluidos() throws IOException {
        return generateTemporaryFile(service.generateExcluidos(), "contratados-excluidos.pdf",
                MediaType.APPLICATION_PDF);
    }

    @GetMapping("/envios/{fecha}/{envio}")
    public ResponseEntity<Resource> generateEnvio(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime fecha,
            @PathVariable Integer envio) throws IOException {
        return generateTemporaryFile(service.generateEnvio(fecha, envio),
                "contratados-envio-" + envio + ".pdf", MediaType.APPLICATION_PDF);
    }
}
