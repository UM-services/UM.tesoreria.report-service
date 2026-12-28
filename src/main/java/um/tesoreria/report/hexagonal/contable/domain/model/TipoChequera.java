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
public class TipoChequera {
    private Integer tipoChequeraId;
    private String nombre;
    private Integer geograficaId;
    private Geografica geografica;
}
