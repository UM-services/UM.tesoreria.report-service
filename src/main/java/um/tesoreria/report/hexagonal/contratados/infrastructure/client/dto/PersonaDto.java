package um.tesoreria.report.hexagonal.contratados.infrastructure.client.dto;

import java.math.BigDecimal;

public record PersonaDto(
        Long uniqueId,
        BigDecimal personaId,
        Integer documentoId,
        String apellido,
        String nombre,
        String sexo,
        String cuit,
        String cbu) {
}
