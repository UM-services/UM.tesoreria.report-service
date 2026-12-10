package um.tesoreria.report.hexagonal.chequeras.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.report.hexagonal.chequeras.domain.model.DestinoPlanilla;
import um.tesoreria.report.hexagonal.chequeras.domain.model.FormatoPlanilla;
import um.tesoreria.report.hexagonal.chequeras.domain.model.OrigenPlanilla;
import um.tesoreria.report.hexagonal.chequeras.domain.ports.in.GenerateEstadoChequeraUseCase;
import um.tesoreria.report.hexagonal.chequeras.domain.ports.in.GenerateMateriasInscriptasUseCase;
import um.tesoreria.report.hexagonal.chequeras.domain.ports.in.GeneratePlanillaBorradorUseCase;
import um.tesoreria.report.hexagonal.chequeras.domain.ports.in.GeneratePlanillaBorradorVerticalUseCase;
import um.tesoreria.report.hexagonal.chequeras.domain.ports.in.GeneratePlanillaDetalleUseCase;
import um.tesoreria.report.hexagonal.chequeras.domain.ports.in.GeneratePlanillaDetalleVerticalUseCase;
import um.tesoreria.report.hexagonal.chequeras.domain.ports.in.GeneratePlanillaDetalleZipUseCase;
import um.tesoreria.report.hexagonal.chequeras.domain.ports.in.GeneratePlanillaPagosUseCase;
import um.tesoreria.report.hexagonal.chequeras.domain.ports.in.GenerateConsolidadoEmisionPdfUseCase;
import um.tesoreria.report.hexagonal.chequeras.domain.ports.in.GenerateConsolidadoEmisionXlsxUseCase;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChequerasReportService {

    private final GeneratePlanillaDetalleUseCase generatePlanillaDetalleUseCase;
    private final GeneratePlanillaDetalleVerticalUseCase generatePlanillaDetalleVerticalUseCase;
    private final GeneratePlanillaDetalleZipUseCase generatePlanillaDetalleZipUseCase;
    private final GeneratePlanillaBorradorUseCase generatePlanillaBorradorUseCase;
    private final GeneratePlanillaBorradorVerticalUseCase generatePlanillaBorradorVerticalUseCase;
    private final GeneratePlanillaPagosUseCase generatePlanillaPagosUseCase;
    private final GenerateMateriasInscriptasUseCase generateMateriasInscriptasUseCase;
    private final GenerateEstadoChequeraUseCase generateEstadoChequeraUseCase;
    private final GenerateConsolidadoEmisionXlsxUseCase generateConsolidadoEmisionXlsxUseCase;
    private final GenerateConsolidadoEmisionPdfUseCase generateConsolidadoEmisionPdfUseCase;

    public String generatePlanillaDetalle(Integer facultadId, Integer lectivoId, Integer geograficaId) {
        return generatePlanillaDetalleUseCase.generatePlanillaDetalle(facultadId, lectivoId, geograficaId);
    }

    public String generatePlanillaDetalleVertical(Integer facultadId, Integer lectivoId, Integer geograficaId) {
        return generatePlanillaDetalleVerticalUseCase.generatePlanillaDetalle(facultadId, lectivoId, geograficaId);
    }

    public String generatePlanillaDetalleZip(Integer lectivoId, FormatoPlanilla formato,
                                             OrigenPlanilla origen, List<DestinoPlanilla> destinos) {
        return generatePlanillaDetalleZipUseCase.generatePlanillaDetalleZip(lectivoId, formato, origen, destinos);
    }

    public String generatePlanillaBorrador(Integer facultadId, Integer lectivoId, Integer geograficaId) {
        return generatePlanillaBorradorUseCase.generatePlanillaBorrador(facultadId, lectivoId, geograficaId);
    }

    public String generatePlanillaBorradorVertical(Integer facultadId, Integer lectivoId, Integer geograficaId) {
        return generatePlanillaBorradorVerticalUseCase.generatePlanillaBorrador(facultadId, lectivoId, geograficaId);
    }

    public String generatePlanillaPagos(Integer facultadId, Integer tipoChequeraId, Integer lectivoId) {
        return generatePlanillaPagosUseCase.generatePlanillaPagos(facultadId, tipoChequeraId, lectivoId);
    }

    public String generatePlanillaPagos(Integer facultadId, Integer tipoChequeraId, Integer lectivoId,
                                        Integer geograficaId) {
        return generatePlanillaPagosUseCase.generatePlanillaPagos(facultadId, tipoChequeraId, lectivoId, geograficaId);
    }

    public String generateEstadoChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                         Integer alternativaId) {
        return generateEstadoChequeraUseCase.generateEstadoChequera(facultadId, tipoChequeraId, chequeraSerieId,
                alternativaId);
    }

    public String generateMateriasInscriptas(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                            Integer alternativaId) {
        return generateMateriasInscriptasUseCase.generateMateriasInscriptas(facultadId, tipoChequeraId,
                chequeraSerieId, alternativaId);
    }

    public String generateConsolidadoEmisionXlsx(Integer anho, Integer mes, Integer plazo) {
        return generateConsolidadoEmisionXlsxUseCase.generate(anho, mes, plazo);
    }

    public String generateConsolidadoEmisionPdf(Integer anho, Integer mes, Integer plazo) {
        return generateConsolidadoEmisionPdfUseCase.generate(anho, mes, plazo);
    }
}
