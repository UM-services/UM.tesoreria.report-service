package um.tesoreria.report.hexagonal.contratados.infrastructure.client.dto;

import java.math.BigDecimal;

/** Fila de `vw_contrato_excluido`. */
public record ContratoExcluidoDto(
        String personakey,
        BigDecimal personaId,
        Integer documentoId,
        String apellidonombre,
        BigDecimal total) {
}
