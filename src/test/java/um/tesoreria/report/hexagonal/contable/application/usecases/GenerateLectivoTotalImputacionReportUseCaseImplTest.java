package um.tesoreria.report.hexagonal.contable.application.usecases;

import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.env.Environment;
import um.tesoreria.report.hexagonal.contable.domain.model.Cuenta;
import um.tesoreria.report.hexagonal.contable.domain.model.Facultad;
import um.tesoreria.report.hexagonal.contable.domain.model.Geografica;
import um.tesoreria.report.hexagonal.contable.domain.model.Lectivo;
import um.tesoreria.report.hexagonal.contable.domain.model.LectivoTotalImputacion;
import um.tesoreria.report.hexagonal.contable.domain.model.Producto;
import um.tesoreria.report.hexagonal.contable.domain.model.TipoChequera;
import um.tesoreria.report.hexagonal.contable.domain.ports.out.LectivoNombreRepository;
import um.tesoreria.report.hexagonal.contable.domain.ports.out.LectivoTotalImputacionRepository;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GenerateLectivoTotalImputacionReportUseCaseImplTest {

    @TempDir
    Path tempDir;

    private final Environment environment = mock(Environment.class);
    private final LectivoTotalImputacionRepository repository = mock(LectivoTotalImputacionRepository.class);
    private final LectivoNombreRepository lectivoNombreRepository = mock(LectivoNombreRepository.class);
    private final GenerateLectivoTotalImputacionReportUseCaseImpl useCase =
            new GenerateLectivoTotalImputacionReportUseCaseImpl(environment, repository, lectivoNombreRepository);

    private String pathReports() {
        when(environment.getProperty("path.reports")).thenReturn(tempDir + File.separator);
        return tempDir + File.separator;
    }

    private static LectivoTotalImputacion imputacion(boolean conNombres) {
        var facultad = conNombres ? Facultad.builder().facultadId(6).nombre("Ciencias Económicas").build() : null;
        var lectivo = conNombres ? Lectivo.builder().lectivoId(38).nombre("2027").build() : null;
        var producto = conNombres ? Producto.builder().productoId(5).nombre("Matrícula").build() : null;
        var geografica = conNombres ? Geografica.builder().geograficaId(3).nombre("Sede Centro").build() : null;
        var tipo = conNombres
                ? TipoChequera.builder().tipoChequeraId(2).nombre("Grado").geograficaId(3).geografica(geografica).build()
                : null;
        var cuenta = conNombres ? Cuenta.builder().numeroCuenta(new BigDecimal("10101010001")).nombre("Caja").build() : null;
        return LectivoTotalImputacion.builder()
                .lectivoTotalImputacionId(1L)
                .facultadId(6)
                .lectivoId(38)
                .tipoChequeraId(2)
                .productoId(5)
                .numeroCuenta(new BigDecimal("10101010001"))
                .facultad(facultad)
                .lectivo(lectivo)
                .tipoChequera(tipo)
                .producto(producto)
                .cuenta(cuenta)
                .build();
    }

    // protects=el Excel usa el nombre del lectivo para la hoja y vuelca los seis campos con sus descripciones; fails_when=cambia el orden de columnas, falta un dato o la hoja no toma el nombre; no_claim=no prueba el formato visual de Excel
    @Test
    void generateReport_usesLectivoNameAndWritesTheRows() throws IOException {
        pathReports();
        when(lectivoNombreRepository.findNombreByLectivoId(38)).thenReturn("2027");
        when(repository.findAllByLectivo(38)).thenReturn(List.of(imputacion(true)));

        String filename = useCase.generateReport(38);

        assertThat(filename).isEqualTo(tempDir + File.separator + "lectivototalimputacion.38.xlsx");
        try (var input = new FileInputStream(filename); var book = new XSSFWorkbook(input)) {
            XSSFSheet sheet = book.getSheetAt(0);
            assertThat(book.getSheetName(0)).isEqualTo("2027");
            assertThat(sheet.getRow(0).getCell(0).getStringCellValue()).isEqualTo("Facultad");
            assertThat(sheet.getRow(0).getCell(5).getStringCellValue()).isEqualTo("Nombre Cuenta");
            var row = sheet.getRow(1);
            assertThat(row.getCell(0).getStringCellValue()).isEqualTo("Ciencias Económicas");
            assertThat(row.getCell(1).getStringCellValue()).isEqualTo("Grado");
            assertThat(row.getCell(2).getStringCellValue()).isEqualTo("Sede Centro");
            assertThat(row.getCell(3).getStringCellValue()).isEqualTo("Matrícula");
            assertThat(row.getCell(4).getStringCellValue()).isEqualTo("10101010001");
            assertThat(row.getCell(5).getStringCellValue()).isEqualTo("Caja");
        }
    }

    // protects=si faltan las descripciones se usan los ids y si falla la consulta del lectivo la hoja cae a "Imputaciones" sin abortar; fails_when=se pierde la fila, el fallback o la generación completa; no_claim=no prueba errores de escritura de archivo
    @Test
    void generateReport_fallsBackToIdsAndDefaultSheetName() throws IOException {
        pathReports();
        when(lectivoNombreRepository.findNombreByLectivoId(38)).thenThrow(new IllegalStateException("core caído"));
        when(repository.findAllByLectivo(38)).thenReturn(List.of(imputacion(false)));

        String filename = useCase.generateReport(38);

        try (var input = new FileInputStream(filename); var book = new XSSFWorkbook(input)) {
            XSSFSheet sheet = book.getSheetAt(0);
            assertThat(book.getSheetName(0)).isEqualTo("Imputaciones");
            var row = sheet.getRow(1);
            assertThat(row.getCell(0).getStringCellValue()).isEqualTo("6");
            assertThat(row.getCell(1).getStringCellValue()).isEqualTo("2");
            assertThat(row.getCell(2).getStringCellValue()).isEqualTo("");
            assertThat(row.getCell(3).getStringCellValue()).isEqualTo("5");
            assertThat(row.getCell(4).getStringCellValue()).isEqualTo("10101010001");
            assertThat(row.getCell(5).getStringCellValue()).isEqualTo("");
        }
    }
}
