package um.tesoreria.report.hexagonal.recibos.infrastructure.client.dto;

import lombok.Data;

/**
 * Espejo parcial de ChequeraSerie del core: sólo los identificadores que usa el módulo de recibos.
 */
@Data
public class ReciboChequeraSerieDto {
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
}
