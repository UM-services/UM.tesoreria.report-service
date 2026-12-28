package um.tesoreria.report.hexagonal.chequeras.infrastructure.client.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CuotaPeriodoDto {
    private Integer mes;
    private Integer anho;
    private Long cantidad;

}
