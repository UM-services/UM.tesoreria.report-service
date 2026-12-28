package um.tesoreria.report.hexagonal.contable.infrastructure.client.dto;

import lombok.Data;

@Data
public class TipoChequeraDto {
    private Integer tipoChequeraId;
    private String nombre = "";
    private Integer geograficaId;
    private GeograficaDto geografica;
}
