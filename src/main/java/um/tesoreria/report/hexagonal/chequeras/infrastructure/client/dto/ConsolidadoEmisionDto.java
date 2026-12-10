package um.tesoreria.report.hexagonal.chequeras.infrastructure.client.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ConsolidadoEmisionDto {

    private Integer facultadId;
    private String facultadNombre;
    private Integer lectivoId;
    private String lectivoNombre;
    private Integer tipoChequeraId;
    private String tipoChequeraNombre;
    private Integer geograficaId;
    private String geograficaNombre;
    private Long emitidas;
    private BigDecimal totalEmitido;
    private Long cobradas;
    private BigDecimal totalCobrado;

}
