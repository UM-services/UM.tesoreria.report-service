package um.tesoreria.report.hexagonal.contratados.infrastructure.client.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Factura de contrato (`/api/tesoreria/core/contratofactura/...`). */
public record ContratoFacturaDto(
        Long contratofacturaId,
        Long contratoId,
        Integer comprobanteId,
        Integer prefijo,
        Long numerocomprobante,
        OffsetDateTime fecha,
        BigDecimal importe,
        Byte pendiente,
        Byte excluido,
        OffsetDateTime acreditacion,
        Integer envio,
        String cbu) {
}
