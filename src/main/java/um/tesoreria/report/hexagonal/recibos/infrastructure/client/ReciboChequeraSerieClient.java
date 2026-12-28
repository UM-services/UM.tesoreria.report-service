package um.tesoreria.report.hexagonal.recibos.infrastructure.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import um.tesoreria.report.hexagonal.recibos.infrastructure.client.dto.ReciboChequeraSerieDto;

import java.math.BigDecimal;
import java.util.List;

@FeignClient(
        name = "tesoreria-core-service",
        contextId = "reciboChequeraSerieClient",
        path = "/api/tesoreria/core/chequeraSerie"
)
public interface ReciboChequeraSerieClient {

    @GetMapping("/personaLectivo/{personaId}/{documentoId}/{lectivoId}")
    List<ReciboChequeraSerieDto> findAllByPersonaLectivo(@PathVariable("personaId") BigDecimal personaId,
                                                         @PathVariable("documentoId") Integer documentoId,
                                                         @PathVariable("lectivoId") Integer lectivoId);
}
