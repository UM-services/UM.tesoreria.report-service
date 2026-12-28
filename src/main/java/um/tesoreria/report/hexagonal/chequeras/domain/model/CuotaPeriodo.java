package um.tesoreria.report.hexagonal.chequeras.domain.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CuotaPeriodo {
    private Integer mes;
    private Integer anho;
    private Long cantidad;

}
