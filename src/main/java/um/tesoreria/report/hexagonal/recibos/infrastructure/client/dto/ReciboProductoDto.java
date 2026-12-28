package um.tesoreria.report.hexagonal.recibos.infrastructure.client.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReciboProductoDto {
    private Integer productoId;
    private String nombre;
}
