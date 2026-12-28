package um.tesoreria.report.hexagonal.contable.infrastructure.client.mapper;

import org.junit.jupiter.api.Test;
import um.tesoreria.report.hexagonal.contable.infrastructure.client.dto.CuentaDto;
import um.tesoreria.report.hexagonal.contable.infrastructure.client.dto.FacultadDto;
import um.tesoreria.report.hexagonal.contable.infrastructure.client.dto.GeograficaDto;
import um.tesoreria.report.hexagonal.contable.infrastructure.client.dto.LectivoDto;
import um.tesoreria.report.hexagonal.contable.infrastructure.client.dto.LectivoTotalImputacionDto;
import um.tesoreria.report.hexagonal.contable.infrastructure.client.dto.ProductoDto;
import um.tesoreria.report.hexagonal.contable.infrastructure.client.dto.TipoChequeraDto;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ContableMapperTest {

    private final ContableMapper mapper = new ContableMapper();

    // protects=la planilla de imputación conserva todos los campos y resúmenes locales que informa el core; fails_when=se cruza o pierde facultad, lectivo, tipo, geográfica, producto o cuenta; no_claim=no prueba el JSON real del core
    @Test
    void toDomain_mapsAllLocalReadModels() {
        GeograficaDto geografica = new GeograficaDto();
        geografica.setGeograficaId(3);
        geografica.setNombre("Sede Centro");
        TipoChequeraDto tipo = new TipoChequeraDto();
        tipo.setTipoChequeraId(2);
        tipo.setNombre("Grado");
        tipo.setGeograficaId(3);
        tipo.setGeografica(geografica);
        FacultadDto facultad = new FacultadDto();
        facultad.setFacultadId(6);
        facultad.setNombre("Ciencias Económicas");
        LectivoDto lectivo = new LectivoDto();
        lectivo.setLectivoId(38);
        lectivo.setNombre("2027");
        ProductoDto producto = new ProductoDto();
        producto.setProductoId(5);
        producto.setNombre("Matrícula");
        CuentaDto cuenta = new CuentaDto();
        cuenta.setNumeroCuenta(new BigDecimal("10101010001"));
        cuenta.setNombre("Caja");

        LectivoTotalImputacionDto dto = new LectivoTotalImputacionDto();
        dto.setLectivoTotalImputacionId(99L);
        dto.setFacultadId(6);
        dto.setLectivoId(38);
        dto.setTipoChequeraId(2);
        dto.setProductoId(5);
        dto.setNumeroCuenta(new BigDecimal("10101010001"));
        dto.setFacultad(facultad);
        dto.setLectivo(lectivo);
        dto.setTipoChequera(tipo);
        dto.setProducto(producto);
        dto.setCuenta(cuenta);

        var result = mapper.toDomain(dto);

        assertThat(result.getLectivoTotalImputacionId()).isEqualTo(99L);
        assertThat(result.getFacultadId()).isEqualTo(6);
        assertThat(result.getLectivoId()).isEqualTo(38);
        assertThat(result.getTipoChequeraId()).isEqualTo(2);
        assertThat(result.getProductoId()).isEqualTo(5);
        assertThat(result.getNumeroCuenta()).isEqualByComparingTo("10101010001");
        assertThat(result.getFacultad().getFacultadId()).isEqualTo(6);
        assertThat(result.getFacultad().getNombre()).isEqualTo("Ciencias Económicas");
        assertThat(result.getLectivo().getNombre()).isEqualTo("2027");
        assertThat(result.getTipoChequera().getNombre()).isEqualTo("Grado");
        assertThat(result.getTipoChequera().getGeograficaId()).isEqualTo(3);
        assertThat(result.getTipoChequera().getGeografica().getNombre()).isEqualTo("Sede Centro");
        assertThat(result.getProducto().getNombre()).isEqualTo("Matrícula");
        assertThat(result.getCuenta().getNombre()).isEqualTo("Caja");
    }

    // protects=los DTOs nulos se mapean a null y no rompen el armado de la planilla; fails_when=NullPointerException o modelo vacío con datos inventados; no_claim=no valida datos faltantes del core
    @Test
    void toDomain_mapsNullsToNull() {
        assertThat(mapper.toDomain((CuentaDto) null)).isNull();
        assertThat(mapper.toDomain((LectivoTotalImputacionDto) null)).isNull();
        var result = mapper.toDomain(new LectivoTotalImputacionDto());
        assertThat(result).isNotNull();
        assertThat(result.getFacultad()).isNull();
        assertThat(result.getLectivo()).isNull();
        assertThat(result.getTipoChequera()).isNull();
        assertThat(result.getProducto()).isNull();
        assertThat(result.getCuenta()).isNull();
    }
}
