package um.tesoreria.report.hexagonal.chequeras.infrastructure.client.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.report.hexagonal.chequeras.domain.model.ConsolidadoEmision;
import um.tesoreria.report.hexagonal.chequeras.domain.ports.out.ConsolidadoEmisionRepository;
import um.tesoreria.report.hexagonal.chequeras.infrastructure.client.ConsolidadoEmisionClient;
import um.tesoreria.report.hexagonal.chequeras.infrastructure.client.dto.ConsolidadoEmisionDto;

import java.util.Objects;

@Component
@RequiredArgsConstructor
public class FeignConsolidadoEmisionRepositoryAdapter implements ConsolidadoEmisionRepository {

    private final ConsolidadoEmisionClient client;

    @Override
    public ConsolidadoEmision consultar(Integer anho, Integer mes, Integer plazo) {
        var filas = Objects.requireNonNull(client.consultar(anho, mes, plazo),
                "El core devolvió un cuerpo vacío en el consolidado de emisión");
        return new ConsolidadoEmision(anho, mes, plazo, filas.stream().map(this::fila).toList());
    }

    private ConsolidadoEmision.Fila fila(ConsolidadoEmisionDto dto) {
        return new ConsolidadoEmision.Fila(dto.getFacultadId(), dto.getFacultadNombre(), dto.getLectivoId(),
                dto.getLectivoNombre(), dto.getTipoChequeraId(), dto.getTipoChequeraNombre(), dto.getGeograficaId(),
                dto.getGeograficaNombre(), dto.getEmitidas(), dto.getTotalEmitido(), dto.getCobradas(),
                dto.getTotalCobrado());
    }

}
