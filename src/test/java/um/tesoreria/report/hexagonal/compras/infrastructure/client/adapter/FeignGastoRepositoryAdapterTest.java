package um.tesoreria.report.hexagonal.compras.infrastructure.client.adapter;

import org.junit.jupiter.api.Test;
import um.tesoreria.report.hexagonal.compras.domain.model.Gasto;
import um.tesoreria.report.hexagonal.compras.infrastructure.client.ArticuloClient;
import um.tesoreria.report.hexagonal.compras.infrastructure.client.dto.ArticuloDto;
import um.tesoreria.report.hexagonal.contable.infrastructure.client.CuentaClient;
import um.tesoreria.report.hexagonal.contable.infrastructure.client.dto.CuentaPlanDto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FeignGastoRepositoryAdapterTest {

    private final ArticuloClient articuloClient = mock(ArticuloClient.class);
    private final CuentaClient cuentaClient = mock(CuentaClient.class);
    private final FeignGastoRepositoryAdapter adapter = new FeignGastoRepositoryAdapter(articuloClient, cuentaClient);

    private static ArticuloDto articulo(Long id, String nombre, String tipo) {
        ArticuloDto dto = new ArticuloDto();
        dto.setArticuloId(id);
        dto.setNombre(nombre);
        dto.setTipo(tipo);
        dto.setNumeroCuenta(new BigDecimal("10101010001"));
        dto.setDirecto((byte) 1);
        return dto;
    }

    // protects=sólo pasan los artículos de tipo gasto (sin importar mayúsculas ni espacios) y cada campo llega al gasto sin cruzarse; fails_when=entran artículos de otro tipo o se pierde un campo; no_claim=no prueba la llamada HTTP real al core
    @Test
    void findAllGastos_keepsOnlyGastosAndMapsTheFields() {
        when(articuloClient.findAll()).thenReturn(List.of(
                articulo(1L, "Fotocopias", "gasto"),
                articulo(2L, "Resma", "bien"),
                articulo(3L, "Limpieza", " Gasto "),
                articulo(4L, "Sin tipo", null)));

        assertThat(adapter.findAllGastos()).containsExactly(
                new Gasto(1L, "Fotocopias", new BigDecimal("10101010001"), (byte) 1),
                new Gasto(3L, "Limpieza", new BigDecimal("10101010001"), (byte) 1));
    }

    // protects=una respuesta nula del core es una lista vacía y no un error; fails_when=NullPointerException con respuesta nula; no_claim=no prueba el comportamiento si el core responde con error HTTP
    @Test
    void findAllGastos_treatsANullResponseAsEmpty() {
        when(articuloClient.findAll()).thenReturn(null);

        assertThat(adapter.findAllGastos()).isEmpty();
    }

    // protects=los nombres de cuenta se indexan por número y se descartan las filas incompletas; fails_when=se cruzan números y nombres o una cuenta sin nombre rompe el listado; no_claim=no prueba cuentas repetidas
    @Test
    void findNombresCuentas_indexesByNumeroAndSkipsIncompleteRows() {
        CuentaPlanDto caja = new CuentaPlanDto();
        caja.setNumeroCuenta(new BigDecimal("10101010001"));
        caja.setNombre("Caja");
        CuentaPlanDto sinNombre = new CuentaPlanDto();
        sinNombre.setNumeroCuenta(new BigDecimal("10101010002"));
        when(cuentaClient.findAll()).thenReturn(List.of(caja, sinNombre));

        assertThat(adapter.findNombresCuentas()).isEqualTo(Map.of(new BigDecimal("10101010001"), "Caja"));
    }
}