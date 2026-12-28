package um.tesoreria.report.hexagonal.compras.infrastructure.client.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.report.hexagonal.compras.domain.model.Gasto;
import um.tesoreria.report.hexagonal.compras.domain.ports.out.GastoRepository;
import um.tesoreria.report.hexagonal.compras.infrastructure.client.ArticuloClient;
import um.tesoreria.report.hexagonal.compras.infrastructure.client.CuentaGastoClient;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class FeignGastoRepositoryAdapter implements GastoRepository {

    static final String TIPO_GASTO = "gasto";

    private final ArticuloClient articuloClient;
    private final CuentaGastoClient cuentaClient;

    @Override
    public List<Gasto> findAllGastos() {
        var dtos = articuloClient.findAll();
        if (dtos == null) {
            return List.of();
        }
        return dtos.stream()
                .filter(Objects::nonNull)
                .filter(dto -> dto.getTipo() != null && TIPO_GASTO.equalsIgnoreCase(dto.getTipo().trim()))
                .map(dto -> new Gasto(dto.getArticuloId(), dto.getNombre(), dto.getNumeroCuenta(), dto.getDirecto()))
                .toList();
    }

    @Override
    public Map<BigDecimal, String> findNombresCuentas() {
        Map<BigDecimal, String> nombres = new HashMap<>();
        var dtos = cuentaClient.findAll();
        if (dtos != null) {
            for (var dto : dtos) {
                if (dto != null && dto.getNumeroCuenta() != null && dto.getNombre() != null) {
                    nombres.put(dto.getNumeroCuenta(), dto.getNombre());
                }
            }
        }
        return nombres;
    }
}
