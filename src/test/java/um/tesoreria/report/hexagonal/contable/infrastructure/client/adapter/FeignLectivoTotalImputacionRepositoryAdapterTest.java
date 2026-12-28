package um.tesoreria.report.hexagonal.contable.infrastructure.client.adapter;

import org.junit.jupiter.api.Test;
import um.tesoreria.report.hexagonal.contable.infrastructure.client.LectivoTotalImputacionClient;
import um.tesoreria.report.hexagonal.contable.infrastructure.client.dto.FacultadDto;
import um.tesoreria.report.hexagonal.contable.infrastructure.client.dto.LectivoTotalImputacionDto;
import um.tesoreria.report.hexagonal.contable.infrastructure.client.mapper.ContableMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FeignLectivoTotalImputacionRepositoryAdapterTest {

    private final LectivoTotalImputacionClient client = mock(LectivoTotalImputacionClient.class);
    private final FeignLectivoTotalImputacionRepositoryAdapter adapter =
            new FeignLectivoTotalImputacionRepositoryAdapter(client, new ContableMapper());

    // protects=las filas del core se mapean al modelo local del slice contable; fails_when=se devuelve el DTO o se pierde un campo; no_claim=no prueba la llamada HTTP real
    @Test
    void findAllByLectivo_mapsTheRowsToContableModels() {
        FacultadDto facultad = new FacultadDto();
        facultad.setFacultadId(6);
        facultad.setNombre("Ciencias Económicas");
        LectivoTotalImputacionDto dto = new LectivoTotalImputacionDto();
        dto.setLectivoId(38);
        dto.setFacultad(facultad);
        when(client.findAllByLectivo(38)).thenReturn(List.of(dto));

        var result = adapter.findAllByLectivo(38);

        assertThat(result).singleElement().satisfies(row -> {
            assertThat(row.getLectivoId()).isEqualTo(38);
            assertThat(row.getFacultad().getNombre()).isEqualTo("Ciencias Económicas");
        });
    }

    // protects=una respuesta nula del core es una lista vacía; fails_when=NullPointerException; no_claim=no prueba el comportamiento ante error HTTP
    @Test
    void findAllByLectivo_treatsANullResponseAsEmpty() {
        when(client.findAllByLectivo(38)).thenReturn(null);

        assertThat(adapter.findAllByLectivo(38)).isEmpty();
    }
}
