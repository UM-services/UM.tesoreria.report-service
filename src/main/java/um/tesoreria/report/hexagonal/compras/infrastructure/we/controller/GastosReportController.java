package um.tesoreria.report.hexagonal.compras.infrastructure.web.controller;

import um.tesoreria.report.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.report.hexagonal.compras.domain.ports.in.GenerateGastosExcelUseCase;

@RequierePermiso("report.compras.consultar")
@RestController
@RequestMapping("/api/tesoreria/report/compras/gastos")
@RequiredArgsConstructor
@Slf4j
public class GastosReportController {

    static final MediaType XLSX = MediaType.parseMediaType(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final GenerateGastosExcelUseCase useCase;

    @GetMapping("/excel")
    public ResponseEntity<byte[]> excel() {
        log.debug("Processing GastosReportController.excel");
        byte[] contenido = useCase.generate();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=gastos.xlsx")
                .header(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate")
                .contentType(XLSX)
                .contentLength(contenido.length)
                .body(contenido);
    }
}