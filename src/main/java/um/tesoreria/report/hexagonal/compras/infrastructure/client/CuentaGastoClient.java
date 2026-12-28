package um.tesoreria.report.hexagonal.compras.infrastructure.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import um.tesoreria.report.hexagonal.compras.infrastructure.client.dto.CuentaGastoDto;

import java.util.List;

@FeignClient(
        name = "tesoreria-core-service",
        contextId = "comprasCuentaGastoClient",
        path = "/api/tesoreria/core/cuenta"
)
public interface CuentaGastoClient {

    @GetMapping("/")
    List<CuentaGastoDto> findAll();
}
