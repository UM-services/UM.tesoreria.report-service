package um.tesoreria.report.hexagonal.compras.infrastructure.client.adapter;

import org.junit.jupiter.api.Test;
import um.tesoreria.report.hexagonal.compras.domain.model.Gasto;
import um.tesoreria.report.hexagonal.compras.infrastructure.client.ArticuloClient;
import um.tesoreria.report.hexagonal.compras.infrastructure.client.dto.ArticuloDto;
import um.tesoreria.report.hexagonal.compras.infrastructure.client.CuentaGastoClient;
import um.tesoreria.report.hexagonal.compras.infrastructure.client.dto.CuentaGastoDto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FeignGastoRepositoryAdapterTest {

    private final ArticuloClient articuloClient = mock(ArticuloClient.class);
    private final CuentaGastoClient cuentaClient = mock(CuentaGastoClient.class);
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
        CuentaGastoDto caja = new CuentaGastoDto();
        caja.setNumeroCuenta(new BigDecimal("10101010001"));
        caja.setNombre("Caja");
        CuentaGastoDto sinNombre = new CuentaGastoDto();
        sinNombre.setNumeroCuenta(new BigDecimal("10101010002"));
        when(cuentaClient.findAll()).thenReturn(List.of(caja, sinNombre));

        assertThat(adapter.findNombresCuentas()).isEqualTo(Map.of(new BigDecimal("10101010001"), "Caja"));
    }

    // protects=una respuesta nula del catálogo de cuentas no rompe el reporte; fails_when=NullPointerException con respuesta nula; no_claim=no prueba el comportamiento ante error HTTP
    @Test
    void findNombresCuentas_treatsANullResponseAsEmpty() {
        when(cuentaClient.findAll()).thenReturn(null);

        assertThat(adapter.findNombresCuentas()).isEmpty();
    }
}