package um.tesoreria.report.hexagonal.chequeras.infrastructure.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import um.tesoreria.report.hexagonal.chequeras.infrastructure.client.dto.ConsolidadoEmisionDto;

import java.util.List;

@FeignClient(name = "tesoreria-core-service", contextId = "consolidadoEmisionClient",
        path = "/api/tesoreria/core/consultas/chequeras/consolidado")
public interface ConsolidadoEmisionClient {

    @GetMapping("/{anho}/{mes}/{plazo}")
    List<ConsolidadoEmisionDto> consultar(@PathVariable Integer anho, @PathVariable Integer mes,
                                          @PathVariable Integer plazo);

}
