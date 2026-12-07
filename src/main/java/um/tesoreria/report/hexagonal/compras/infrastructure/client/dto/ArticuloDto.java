package um.tesoreria.report.hexagonal.compras.infrastructure.client.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ArticuloDto {
    private Long articuloId;
    private String nombre;
    private BigDecimal numeroCuenta;
    private String tipo;
    private Byte directo;
}