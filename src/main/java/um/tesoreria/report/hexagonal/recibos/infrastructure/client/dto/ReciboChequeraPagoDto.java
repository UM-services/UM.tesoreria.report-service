package um.tesoreria.report.hexagonal.recibos.infrastructure.client.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Espejo parcial de ChequeraPago del core: año, mes y producto para armar cada recibo.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReciboChequeraPagoDto {
    private Long chequeraPagoId;
    private Integer productoId;
    private Integer anho;
    private Integer mes;
    private ReciboProductoDto producto;
}
