package um.tesoreria.report.hexagonal.contable.infrastructure.client.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.report.hexagonal.contable.domain.ports.out.LectivoNombreRepository;
import um.tesoreria.report.hexagonal.contable.infrastructure.client.LectivoReporteClient;

@Component
@RequiredArgsConstructor
public class FeignLectivoNombreRepositoryAdapter implements LectivoNombreRepository {

    private final LectivoReporteClient client;

    @Override
    public String findNombreByLectivoId(Integer lectivoId) {
        var dto = client.findByLectivoId(lectivoId);
        return dto == null ? null : dto.getNombre();
    }
}
