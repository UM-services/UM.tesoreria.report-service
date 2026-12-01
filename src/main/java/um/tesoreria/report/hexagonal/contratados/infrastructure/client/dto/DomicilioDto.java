package um.tesoreria.report.hexagonal.contratados.infrastructure.client.dto;

/** Domicilio de la persona (respuesta de `/api/tesoreria/core/domicilio/unique/...`). */
public record DomicilioDto(
        Long domicilioId,
        String calle,
        String puerta,
        String piso,
        String dpto,
        String telefono,
        String codigoPostal,
        Integer provinciaId) {
}
