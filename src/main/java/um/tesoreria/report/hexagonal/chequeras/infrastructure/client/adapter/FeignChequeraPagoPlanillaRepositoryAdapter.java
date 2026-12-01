package um.tesoreria.report.hexagonal.chequeras.infrastructure.client.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.report.hexagonal.chequeras.domain.model.ChequeraPagoPlanilla;
import um.tesoreria.report.hexagonal.chequeras.domain.ports.out.ChequeraPagoPlanillaRepository;
import um.tesoreria.report.hexagonal.chequeras.infrastructure.client.ChequeraPagoClient;
import um.tesoreria.report.hexagonal.chequeras.infrastructure.client.dto.ChequeraPagoPlanillaDto;

import java.util.List;

@Component
@RequiredArgsConstructor
public class FeignChequeraPagoPlanillaRepositoryAdapter implements ChequeraPagoPlanillaRepository {

    private final ChequeraPagoClient client;

    @Override
    public List<ChequeraPagoPlanilla> findPlanilla(Integer facultadId, Integer tipoChequeraId, Integer lectivoId,
                                                   Integer geograficaId) {
        return client.findPlanilla(facultadId, tipoChequeraId, lectivoId, geograficaId).stream()
                .map(this::toDomain)
                .toList();
    }

    private ChequeraPagoPlanilla toDomain(ChequeraPagoPlanillaDto dto) {
        return ChequeraPagoPlanilla.builder()
                .chequeraPagoId(dto.getChequeraPagoId())
                .facultadId(dto.getFacultadId())
                .facultadNombre(dto.getFacultadNombre())
                .tipoChequeraId(dto.getTipoChequeraId())
                .tipoChequeraNombre(dto.getTipoChequeraNombre())
                .chequeraSerieId(dto.getChequeraSerieId())
                .lectivoId(dto.getLectivoId())
                .lectivoNombre(dto.getLectivoNombre())
                .geograficaId(dto.getGeograficaId())
                .geograficaNombre(dto.getGeograficaNombre())
                .personaId(dto.getPersonaId())
                .documentoId(dto.getDocumentoId())
                .apellido(dto.getApellido())
                .nombre(dto.getNombre())
                .mes(dto.getMes())
                .anho(dto.getAnho())
                .fecha(dto.getFecha())
                .importe(dto.getImporte())
                .tipoPagoNombre(dto.getTipoPagoNombre())
                .emailInstitucional(dto.getEmailInstitucional())
                .emailPersonal(dto.getEmailPersonal())
                .build();
    }

}
