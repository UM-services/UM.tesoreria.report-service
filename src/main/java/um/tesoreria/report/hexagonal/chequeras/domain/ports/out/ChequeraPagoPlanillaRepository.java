package um.tesoreria.report.hexagonal.chequeras.domain.ports.out;

import um.tesoreria.report.hexagonal.chequeras.domain.model.ChequeraPagoPlanilla;

import java.util.List;

public interface ChequeraPagoPlanillaRepository {

    List<ChequeraPagoPlanilla> findPlanilla(Integer facultadId, Integer tipoChequeraId, Integer lectivoId,
                                            Integer geograficaId);

}
