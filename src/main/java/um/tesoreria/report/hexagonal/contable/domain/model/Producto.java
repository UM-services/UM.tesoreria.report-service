package um.tesoreria.report.hexagonal.contable.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Read model local del slice contable: sólo los datos que usa la planilla de imputación. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Producto {
    private Integer productoId;
    private String nombre;
}
