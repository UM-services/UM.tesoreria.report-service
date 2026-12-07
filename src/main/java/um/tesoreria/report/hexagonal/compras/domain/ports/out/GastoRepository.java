package um.tesoreria.report.hexagonal.compras.domain.ports.out;

import um.tesoreria.report.hexagonal.compras.domain.model.Gasto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface GastoRepository {

    /** Todos los gastos, sin paginar. */
    List<Gasto> findAllGastos();

    /** Nombre de cada cuenta del plan por su número. */
    Map<BigDecimal, String> findNombresCuentas();
}