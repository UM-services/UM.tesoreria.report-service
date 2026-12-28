package um.tesoreria.report.hexagonal.recibos.infrastructure.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import um.tesoreria.report.hexagonal.recibos.infrastructure.client.dto.ReciboChequeraPagoDto;

import java.util.List;

@FeignClient(
        name = "tesoreria-core-service",
        contextId = "reciboChequeraPagoClient",
        path = "/api/tesoreria/core/chequeraPago"
)
public interface ReciboChequeraPagoClient {

    @GetMapping("/chequera/{facultadId}/{tipoChequeraId}/{chequeraSerieId}")
    List<ReciboChequeraPagoDto> findAllByChequera(@PathVariable("facultadId") Integer facultadId,
                                                  @PathVariable("tipoChequeraId") Integer tipoChequeraId,
                                                  @PathVariable("chequeraSerieId") Long chequeraSerieId);
}
