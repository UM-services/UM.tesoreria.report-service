package um.tesoreria.report.hexagonal.compras.infrastructure.client.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * Espejo parcial del catálogo de cuentas del core: sólo lo que necesita el reporte de gastos.
 */
@Data
public class CuentaGastoDto {
    private BigDecimal numeroCuenta;
    private String nombre;
}
