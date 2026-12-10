package um.tesoreria.report.hexagonal.chequeras.domain.ports.in;

public interface GenerateConsolidadoEmisionXlsxUseCase {

    String generate(Integer anho, Integer mes, Integer plazo);

}
