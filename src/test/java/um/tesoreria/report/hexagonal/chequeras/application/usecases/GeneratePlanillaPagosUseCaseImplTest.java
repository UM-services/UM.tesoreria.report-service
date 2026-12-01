package um.tesoreria.report.hexagonal.chequeras.application.usecases;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.env.Environment;
import um.tesoreria.report.hexagonal.chequeras.domain.model.ChequeraPagoPlanilla;
import um.tesoreria.report.hexagonal.chequeras.domain.ports.out.ChequeraPagoPlanillaRepository;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GeneratePlanillaPagosUseCaseImplTest {

    private final Environment environment = mock(Environment.class);
    private final ChequeraPagoPlanillaRepository planillaRepository = mock(ChequeraPagoPlanillaRepository.class);
    private final GeneratePlanillaPagosUseCaseImpl useCase =
            new GeneratePlanillaPagosUseCaseImpl(environment, planillaRepository);

    @TempDir
    Path directorio;

    // protects=la planilla usa las filas planas que entrega core y respeta la sede pedida; fails_when=vuelve al
    // grafo anidado, ignora la sede o escribe columnas corridas.
    @Test
    void escribeLaPlanillaPlanaDeLaSede() throws Exception {
        when(environment.getProperty("path.reports")).thenReturn(directorio + File.separator);
        when(planillaRepository.findPlanilla(14, 38, 1, 1)).thenReturn(List.of(planilla(111)));

        String archivo = useCase.generatePlanillaPagos(14, 38, 1, 1);

        try (Workbook book = WorkbookFactory.create(new File(archivo))) {
            Sheet sheet = book.getSheetAt(0);
            assertThat(sheet.getPhysicalNumberOfRows()).isEqualTo(2);
            assertThat(sheet.getRow(1).getCell(0).getStringCellValue()).isEqualTo("Facultad");
            assertThat(sheet.getRow(1).getCell(1).getStringCellValue()).isEqualTo("Lectivo");
            assertThat(sheet.getRow(1).getCell(2).getStringCellValue()).isEqualTo("Tipo");
            assertThat(sheet.getRow(1).getCell(3).getStringCellValue()).isEqualTo("Sede 1");
            assertThat(sheet.getRow(1).getCell(4).getNumericCellValue()).isEqualTo(111d);
            assertThat(sheet.getRow(1).getCell(5).getStringCellValue()).isEqualTo("Pérez, Ana");
            assertThat(sheet.getRow(1).getCell(10).getStringCellValue()).isEqualTo("Efectivo");
            assertThat(sheet.getRow(1).getCell(11).getStringCellValue()).isEqualTo("institucional@um.edu.ar");
        }
    }

    @Test
    void laVarianteSinSedePideTodasLasSedes() {
        when(environment.getProperty("path.reports")).thenReturn(directorio + File.separator);
        when(planillaRepository.findPlanilla(14, 38, 1, 0)).thenReturn(List.of());

        useCase.generatePlanillaPagos(14, 38, 1);

        verify(planillaRepository).findPlanilla(14, 38, 1, 0);
    }

    private ChequeraPagoPlanilla planilla(int documentoId) {
        return ChequeraPagoPlanilla.builder()
                .chequeraPagoId(1L)
                .facultadId(14)
                .facultadNombre("Facultad")
                .tipoChequeraId(38)
                .tipoChequeraNombre("Tipo")
                .chequeraSerieId(1L)
                .lectivoId(1)
                .lectivoNombre("Lectivo")
                .geograficaId(1)
                .geograficaNombre("Sede 1")
                .personaId(BigDecimal.valueOf(documentoId))
                .documentoId(documentoId)
                .apellido("Pérez")
                .nombre("Ana")
                .mes(1)
                .anho(2026)
                .fecha(OffsetDateTime.parse("2026-03-01T10:00:00-03:00"))
                .importe(BigDecimal.valueOf(1000))
                .tipoPagoNombre("Efectivo")
                .emailInstitucional("institucional@um.edu.ar")
                .emailPersonal("personal@um.edu.ar")
                .build();
    }
}
