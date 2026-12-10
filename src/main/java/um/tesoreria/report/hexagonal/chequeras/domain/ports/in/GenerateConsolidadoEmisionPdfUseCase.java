package um.tesoreria.report.hexagonal.chequeras.domain.ports.in;

public interface GenerateConsolidadoEmisionPdfUseCase {

    String generate(Integer anho, Integer mes, Integer plazo);

}
