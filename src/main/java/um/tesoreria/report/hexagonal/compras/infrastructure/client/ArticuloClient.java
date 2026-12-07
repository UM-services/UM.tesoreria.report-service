package um.tesoreria.report.hexagonal.compras.infrastructure.client;

import um.tesoreria.report.hexagonal.compras.infrastructure.client.dto.ArticuloDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "tesoreria-core-service", contextId = "articuloClient", path = "/api/tesoreria/core/articulo")
public interface ArticuloClient {

    /** Todos los artículos de cualquier tipo; el report se queda con los de tipo {@code gasto}. */
    @GetMapping("/")
    List<ArticuloDto> findAll();
}