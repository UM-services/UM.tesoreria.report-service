package um.tesoreria.report.hexagonal.contable.infrastructure.client.adapter;

import org.junit.jupiter.api.Test;
import um.tesoreria.report.hexagonal.contable.infrastructure.client.LectivoReporteClient;
import um.tesoreria.report.hexagonal.contable.infrastructure.client.dto.LectivoReporteDto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FeignLectivoNombreRepositoryAdapterTest {

    private final LectivoReporteClient client = mock(LectivoReporteClient.class);
    private final FeignLectivoNombreRepositoryAdapter adapter = new FeignLectivoNombreRepositoryAdapter(client);

    // protects=el nombre del lectivo se consulta al endpoint del core y alimenta el nombre de la hoja; fails_when=se pierde el nombre o no se usa el lectivo pedido; no_claim=no prueba la llamada HTTP real
    @Test
    void findNombreByLectivoId_returnsTheNameFromCore() {
        LectivoReporteDto dto = new LectivoReporteDto();
        dto.setLectivoId(38);
        dto.setNombre("2027");
        when(client.findByLectivoId(38)).thenReturn(dto);

        assertThat(adapter.findNombreByLectivoId(38)).isEqualTo("2027");
        verify(client).findByLectivoId(38);
    }

    // protects=si el core no devuelve el lectivo se informa null para conservar el nombre de hoja por defecto; fails_when=NullPointerException o un texto inventado; no_claim=no prueba el fallback del use case
    @Test
    void findNombreByLectivoId_returnsNullWhenCoreReturnsNothing() {
        when(client.findByLectivoId(38)).thenReturn(null);

        assertThat(adapter.findNombreByLectivoId(38)).isNull();
    }
}
