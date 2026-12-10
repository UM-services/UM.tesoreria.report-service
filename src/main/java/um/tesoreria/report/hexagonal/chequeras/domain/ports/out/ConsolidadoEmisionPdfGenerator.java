package um.tesoreria.report.hexagonal.chequeras.domain.ports.out;

import um.tesoreria.report.hexagonal.chequeras.domain.model.ConsolidadoEmision;

import java.io.OutputStream;

/**
 * Dibuja el PDF del consolidado de emisión y lo escribe en {@code out}. No cierra el stream.
 */
public interface ConsolidadoEmisionPdfGenerator {

    void generate(ConsolidadoEmision consolidado, OutputStream out);

}
