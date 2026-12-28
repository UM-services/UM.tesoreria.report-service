package um.tesoreria.report.hexagonal.contable.infrastructure.client.dto;

import lombok.Data;

@Data
public class LectivoDto {
    private Integer lectivoId;
    private String nombre = "";
}
