package um.tesoreria.report.hexagonal.contratados.infrastructure.client.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Contrato de contratados (respuesta de `/api/tesoreria/core/contrato/{id}`). */
public record ContratoDto(
        Long contratoId,
        BigDecimal personaId,
        Integer documentoId,
        OffsetDateTime desde,
        Integer facultadId,
        Integer planId,
        String materiaId,
        Integer geograficaId,
        Integer cargoMateriaId,
        OffsetDateTime primerVencimiento,
        String cargo,
        BigDecimal montoFijo,
        BigDecimal canonMensual,
        BigDecimal canonMensualSinAjuste,
        OffsetDateTime hasta,
        String canonMensualLetras,
        BigDecimal canonTotal,
        String canonTotalLetras,
        Integer meses,
        String mesesLetras,
        Byte ajuste) {
}
