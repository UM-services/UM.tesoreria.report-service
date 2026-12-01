package um.tesoreria.report.hexagonal.chequeras.infrastructure.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import um.tesoreria.report.hexagonal.chequeras.infrastructure.client.dto.ChequeraPagoDto;
import um.tesoreria.report.hexagonal.chequeras.infrastructure.client.dto.ChequeraPagoPlanillaDto;
import java.util.List;

@FeignClient(name = "tesoreria-core-service", contextId = "chequeraPagoClient", path = "/api/tesoreria/core/chequeraPago")
public interface ChequeraPagoClient {

    @GetMapping("/pagos/facultad/{facultadId}/tipoChequera/{tipoChequeraId}/lectivo/{lectivoId}")
    List<ChequeraPagoDto> findAllByFacultadIdAndTipoChequeraIdAndLectivoId(@PathVariable Integer facultadId,
                                                                           @PathVariable Integer tipoChequeraId,
                                                                           @PathVariable Integer lectivoId);

    @GetMapping("/planilla/facultad/{facultadId}/tipoChequera/{tipoChequeraId}/lectivo/{lectivoId}/geografica/{geograficaId}")
    List<ChequeraPagoPlanillaDto> findPlanilla(@PathVariable Integer facultadId,
                                               @PathVariable Integer tipoChequeraId,
                                               @PathVariable Integer lectivoId,
                                               @PathVariable Integer geograficaId);

    @GetMapping("/chequera/{facultadId}/{tipoChequeraId}/{chequeraSerieId}")
    List<ChequeraPagoDto> findAllByChequera(@PathVariable Integer facultadId,
                                            @PathVariable Integer tipoChequeraId,
                                            @PathVariable Long chequeraSerieId);

}