package um.tesoreria.report.hexagonal.chequeras.domain.ports.out;

import um.tesoreria.report.hexagonal.chequeras.domain.model.ConsolidadoEmision;

/**
 * Obtiene del core las filas agregadas del consolidado de emisión.
 */
public interface ConsolidadoEmisionRepository {

    ConsolidadoEmision consultar(Integer anho, Integer mes, Integer plazo);

}
