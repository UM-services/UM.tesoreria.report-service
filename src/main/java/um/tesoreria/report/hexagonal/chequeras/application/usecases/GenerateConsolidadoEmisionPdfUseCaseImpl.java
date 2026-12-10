package um.tesoreria.report.hexagonal.chequeras.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import um.tesoreria.report.hexagonal.chequeras.domain.ports.in.GenerateConsolidadoEmisionPdfUseCase;
import um.tesoreria.report.hexagonal.chequeras.domain.ports.out.ConsolidadoEmisionPdfGenerator;
import um.tesoreria.report.hexagonal.chequeras.domain.ports.out.ConsolidadoEmisionRepository;

import java.io.FileOutputStream;
import java.io.OutputStream;

@Component
@RequiredArgsConstructor
@Slf4j
public class GenerateConsolidadoEmisionPdfUseCaseImpl implements GenerateConsolidadoEmisionPdfUseCase {

    private final Environment environment;
    private final ConsolidadoEmisionRepository repository;
    private final ConsolidadoEmisionPdfGenerator generator;

    @Override
    public String generate(Integer anho, Integer mes, Integer plazo) {
        log.debug("Processing GenerateConsolidadoEmisionPdfUseCaseImpl.generate");
        var consolidado = repository.consultar(anho, mes, plazo);

        String path = environment.getProperty("path.reports", "/tmp/");
        String filename = path + "consolidado-emision-" + anho + "-" + mes + "-" + plazo + "-"
                + System.currentTimeMillis() + ".pdf";

        try (OutputStream out = new FileOutputStream(filename)) {
            generator.generate(consolidado, out);
            return filename;
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo generar el consolidado de emisión en PDF", e);
        }
    }

}
