package um.tesoreria.report.hexagonal.contable.infrastructure.client.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.report.hexagonal.contable.domain.model.Cuenta;
import um.tesoreria.report.hexagonal.contable.domain.model.Facultad;
import um.tesoreria.report.hexagonal.contable.domain.model.Geografica;
import um.tesoreria.report.hexagonal.contable.domain.model.Lectivo;
import um.tesoreria.report.hexagonal.contable.domain.model.LectivoTotalImputacion;
import um.tesoreria.report.hexagonal.contable.domain.model.Producto;
import um.tesoreria.report.hexagonal.contable.domain.model.TipoChequera;
import um.tesoreria.report.hexagonal.contable.infrastructure.client.dto.CuentaDto;
import um.tesoreria.report.hexagonal.contable.infrastructure.client.dto.FacultadDto;
import um.tesoreria.report.hexagonal.contable.infrastructure.client.dto.GeograficaDto;
import um.tesoreria.report.hexagonal.contable.infrastructure.client.dto.LectivoDto;
import um.tesoreria.report.hexagonal.contable.infrastructure.client.dto.LectivoTotalImputacionDto;
import um.tesoreria.report.hexagonal.contable.infrastructure.client.dto.ProductoDto;
import um.tesoreria.report.hexagonal.contable.infrastructure.client.dto.TipoChequeraDto;

@Component
public class ContableMapper {

    public Cuenta toDomain(CuentaDto dto) {
        if (dto == null) {
            return null;
        }
        return Cuenta.builder()
                .numeroCuenta(dto.getNumeroCuenta())
                .nombre(dto.getNombre())
                .build();
    }

    public Facultad toDomain(FacultadDto dto) {
        if (dto == null) {
            return null;
        }
        return Facultad.builder()
                .facultadId(dto.getFacultadId())
                .nombre(dto.getNombre())
                .build();
    }

    public Lectivo toDomain(LectivoDto dto) {
        if (dto == null) {
            return null;
        }
        return Lectivo.builder()
                .lectivoId(dto.getLectivoId())
                .nombre(dto.getNombre())
                .build();
    }

    public Producto toDomain(ProductoDto dto) {
        if (dto == null) {
            return null;
        }
        return Producto.builder()
                .productoId(dto.getProductoId())
                .nombre(dto.getNombre())
                .build();
    }

    public Geografica toDomain(GeograficaDto dto) {
        if (dto == null) {
            return null;
        }
        return Geografica.builder()
                .geograficaId(dto.getGeograficaId())
                .nombre(dto.getNombre())
                .build();
    }

    public TipoChequera toDomain(TipoChequeraDto dto) {
        if (dto == null) {
            return null;
        }
        return TipoChequera.builder()
                .tipoChequeraId(dto.getTipoChequeraId())
                .nombre(dto.getNombre())
                .geograficaId(dto.getGeograficaId())
                .geografica(toDomain(dto.getGeografica()))
                .build();
    }

    public LectivoTotalImputacion toDomain(LectivoTotalImputacionDto dto) {
        if (dto == null) {
            return null;
        }
        return LectivoTotalImputacion.builder()
                .lectivoTotalImputacionId(dto.getLectivoTotalImputacionId())
                .facultadId(dto.getFacultadId())
                .lectivoId(dto.getLectivoId())
                .tipoChequeraId(dto.getTipoChequeraId())
                .productoId(dto.getProductoId())
                .numeroCuenta(dto.getNumeroCuenta())
                .facultad(toDomain(dto.getFacultad()))
                .lectivo(toDomain(dto.getLectivo()))
                .tipoChequera(toDomain(dto.getTipoChequera()))
                .producto(toDomain(dto.getProducto()))
                .cuenta(toDomain(dto.getCuenta()))
                .build();
    }
}
