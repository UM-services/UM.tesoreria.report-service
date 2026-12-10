package um.tesoreria.report.hexagonal.chequeras.application.usecases;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.env.Environment;
import um.tesoreria.report.hexagonal.chequeras.domain.model.ConsolidadoEmision;
import um.tesoreria.report.hexagonal.chequeras.domain.ports.out.ConsolidadoEmisionRepository;

import java.io.FileInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GenerateConsolidadoEmisionXlsxUseCaseImplTest {

    private final ConsolidadoEmisionRepository repository = mock(ConsolidadoEmisionRepository.class);
    private final Environment environment = mock(Environment.class);
    private final GenerateConsolidadoEmisionXlsxUseCaseImpl useCase = new GenerateConsolidadoEmisionXlsxUseCaseImpl(
            environment, repository);

    // protects=el Excel trae encabezado, período, plazo, las 8 columnas y la fila TOTAL; fails_when=falta un dato,
    // cambia el orden de columnas o no totaliza.
    @Test
    void generaElConsolidadoConEncabezadoYTotal(@TempDir Path directorio) throws IOException {
        when(environment.getProperty("path.reports", "/tmp/")).thenReturn(directorio + "/");
        when(repository.consultar(2026, 3, 30)).thenReturn(new ConsolidadoEmision(2026, 3, 30, List.of(
                new ConsolidadoEmision.Fila(14, "Facultad de Ingeniería", 1, "2026", 38, "Grado", 1, "Sede Central",
                        3L, new BigDecimal("2200.00"), 1L, new BigDecimal("1000.00")),
                new ConsolidadoEmision.Fila(14, "Facultad de Ingeniería", 1, "2026", 38, "Grado", 2, "Sede Norte",
                        1L, new BigDecimal("300.00"), 1L, new BigDecimal("300.00")))));

        String filename = useCase.generate(2026, 3, 30);

        try (XSSFWorkbook book = new XSSFWorkbook(new FileInputStream(filename))) {
            XSSFSheet sheet = book.getSheet(GenerateConsolidadoEmisionXlsxUseCaseImpl.HOJA);
            assertThat(texto(sheet, 0, 0)).isEqualTo("UNIVERSIDAD DE MENDOZA");
            assertThat(texto(sheet, 1, 0)).isEqualTo("Consolidado de Emisión de Chequeras");
            assertThat(texto(sheet, 2, 0)).isEqualTo("Período: 03/2026");
            assertThat(texto(sheet, 2, 2)).isEqualTo("Plazo: 30 días");

            int encabezado = GenerateConsolidadoEmisionXlsxUseCaseImpl.FILA_ENCABEZADO;
            assertThat(sheet.getRow(encabezado).getLastCellNum()).isEqualTo((short) 8);
            assertThat(texto(sheet, encabezado, 0)).isEqualTo("Facultad");
            assertThat(texto(sheet, encabezado, 7)).isEqualTo("Total Cobr");

            assertThat(texto(sheet, encabezado + 1, 3)).isEqualTo("Sede Central");
            assertThat(sheet.getRow(encabezado + 1).getCell(4).getNumericCellValue()).isEqualTo(3);
            assertThat(sheet.getRow(encabezado + 1).getCell(7).getNumericCellValue()).isEqualTo(1000);

            int total = encabezado + 4;
            assertThat(texto(sheet, total, 0)).isEqualTo("TOTAL");
            assertThat(sheet.getRow(total).getCell(4).getNumericCellValue()).isEqualTo(4);
            assertThat(sheet.getRow(total).getCell(5).getNumericCellValue()).isEqualTo(2500);
            assertThat(sheet.getRow(total).getCell(6).getNumericCellValue()).isEqualTo(2);
            assertThat(sheet.getRow(total).getCell(7).getNumericCellValue()).isEqualTo(1300);
        }
    }

    private static String texto(XSSFSheet sheet, int fila, int columna) {
        Cell cell = sheet.getRow(fila).getCell(columna);
        return cell == null || cell.getCellType() == CellType.BLANK ? null : cell.getStringCellValue();
    }

}
