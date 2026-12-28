package um.tesoreria.report.hexagonal.contable.infrastructure.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import um.tesoreria.report.hexagonal.contable.infrastructure.client.dto.LectivoReporteDto;

@FeignClient(
        name = "tesoreria-core-service",
        contextId = "contableLectivoReporteClient",
        path = "/api/tesoreria/core/lectivo"
)
public interface LectivoReporteClient {

    @GetMapping("/{lectivoId}")
    LectivoReporteDto findByLectivoId(@PathVariable("lectivoId") Integer lectivoId);
}
