package um.tesoreria.report.hexagonal.chequeras.domain.model;

import java.math.BigDecimal;
import java.util.List;

/**
 * Consolidado de emisión de chequeras de un período. Es un modelo de lectura ya
 * agregado por {@code core-service}; este servicio solo lo exporta a XLSX o PDF.
 */
public record ConsolidadoEmision(Integer anho, Integer mes, Integer plazo, List<Fila> filas) {

    public ConsolidadoEmision {
        filas = filas == null ? List.of() : List.copyOf(filas);
    }

    public record Fila(
            Integer facultadId,
            String facultadNombre,
            Integer lectivoId,
            String lectivoNombre,
            Integer tipoChequeraId,
            String tipoChequeraNombre,
            Integer geograficaId,
            String geograficaNombre,
            Long emitidas,
            BigDecimal totalEmitido,
            Long cobradas,
            BigDecimal totalCobrado) {
    }

    public long totalEmitidas() {
        return filas.stream().mapToLong(fila -> fila.emitidas() == null ? 0 : fila.emitidas()).sum();
    }

    public BigDecimal totalEmitido() {
        return filas.stream()
                .map(fila -> fila.totalEmitido() == null ? BigDecimal.ZERO : fila.totalEmitido())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public long totalCobradas() {
        return filas.stream().mapToLong(fila -> fila.cobradas() == null ? 0 : fila.cobradas()).sum();
    }

    public BigDecimal totalCobrado() {
        return filas.stream()
                .map(fila -> fila.totalCobrado() == null ? BigDecimal.ZERO : fila.totalCobrado())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

}
