package um.tesoreria.report.hexagonal.contratados.infrastructure.client;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import um.tesoreria.report.hexagonal.contratados.infrastructure.client.dto.ComprobanteDto;
import um.tesoreria.report.hexagonal.contratados.infrastructure.client.dto.ContratoDto;
import um.tesoreria.report.hexagonal.contratados.infrastructure.client.dto.ContratoExcluidoDto;
import um.tesoreria.report.hexagonal.contratados.infrastructure.client.dto.ContratoFacturaDto;
import um.tesoreria.report.hexagonal.contratados.infrastructure.client.dto.DomicilioDto;
import um.tesoreria.report.hexagonal.contratados.infrastructure.client.dto.FacultadDto;
import um.tesoreria.report.hexagonal.contratados.infrastructure.client.dto.GeograficaDto;
import um.tesoreria.report.hexagonal.contratados.infrastructure.client.dto.PersonaDto;

/**
 * Lecturas del core para los reportes de contratados. Se usan rutas con path variables (sin
 * query string) y el mismo contrato público que consume el frontend.
 */
@FeignClient(name = "tesoreria-core-service", contextId = "contratadosClient", path = "/api/tesoreria/core")
public interface ContratadosClient {

    @GetMapping("/contrato/{contratoId}")
    ContratoDto findContrato(@PathVariable Long contratoId);

    @GetMapping("/persona/unique/{personaId}/{documentoId}")
    PersonaDto findPersona(@PathVariable BigDecimal personaId, @PathVariable Integer documentoId);

    @GetMapping("/domicilio/unique/{personaId}/{documentoId}")
    DomicilioDto findDomicilio(@PathVariable BigDecimal personaId, @PathVariable Integer documentoId);

    @GetMapping("/facultad/{facultadId}")
    FacultadDto findFacultad(@PathVariable Integer facultadId);

    @GetMapping("/geografica/{geograficaId}")
    GeograficaDto findGeografica(@PathVariable Integer geograficaId);

    @GetMapping("/comprobante/{comprobanteId}")
    ComprobanteDto findComprobante(@PathVariable Integer comprobanteId);

    @GetMapping("/contratofactura/pendientefacultad/{facultadId}/{geograficaId}")
    List<ContratoFacturaDto> findPendientes(@PathVariable Integer facultadId,
            @PathVariable Integer geograficaId);

    @GetMapping("/contratofactura/contrato/{contratoId}")
    List<ContratoFacturaDto> findFacturasByContrato(@PathVariable Long contratoId);

    @GetMapping("/contratofactura/envio/{fecha}/{envio}")
    List<ContratoFacturaDto> findFacturasByEnvio(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime fecha,
            @PathVariable Integer envio);

    @GetMapping("/contratoexcluido/")
    List<ContratoExcluidoDto> findExcluidos();

    @GetMapping("/contrato/persona/{personaId}/{documentoId}")
    List<ContratoDto> findContratosByPersona(@PathVariable BigDecimal personaId,
            @PathVariable Integer documentoId);
}
