package um.tesoreria.report.hexagonal.compras.domain.model;

import java.math.BigDecimal;

/**
 * Gasto (artículo de tipo {@code gasto}) tal como lo informa el core. {@code directo} es 1/0 (o null si el core no lo
 * informa); {@code numeroCuenta} es null si el gasto no tiene cuenta.
 */
public record Gasto(Long articuloId, String nombre, BigDecimal numeroCuenta, Byte directo) {
}