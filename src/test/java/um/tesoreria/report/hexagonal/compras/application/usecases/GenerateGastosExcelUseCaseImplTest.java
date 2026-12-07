package um.tesoreria.report.hexagonal.compras.application.usecases;

import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import um.tesoreria.report.hexagonal.compras.domain.model.Gasto;
import um.tesoreria.report.hexagonal.compras.domain.ports.out.GastoRepository;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GenerateGastosExcelUseCaseImplTest {

    private final GastoRepository repository = mock(GastoRepository.class);
    private final GenerateGastosExcelUseCaseImpl useCase = new GenerateGastosExcelUseCaseImpl(repository);

    private static Gasto gasto(Long id, String nombre, String cuenta, Integer directo) {
        return new Gasto(id, nombre, cuenta == null ? null : new BigDecimal(cuenta),
                directo == null ? null : directo.byteValue());
    }

    private XSSFSheet hoja(byte[] contenido) throws IOException {
        // El libro queda abierto: los tests solo leen y la JVM lo libera al terminar.
        return new XSSFWorkbook(new ByteArrayInputStream(contenido)).getSheet(GenerateGastosExcelUseCaseImpl.HOJA);
    }

    private static String texto(XSSFSheet sheet, int fila, int columna) {
        return sheet.getRow(fila).getCell(columna).getStringCellValue();
    }

    // protects=el Excel trae las columnas de la pantalla en el mismo orden; fails_when=falta una columna, cambia el orden o se pierde la hoja; no_claim=no prueba el aspecto visual en Excel
    @Test
    void generate_writesTheExpectedHeaders() throws IOException {
        when(repository.findAllGastos()).thenReturn(List.of());
        when(repository.findNombresCuentas()).thenReturn(Map.of());

        XSSFSheet sheet = hoja(useCase.generate());

        assertThat(sheet).isNotNull();
        assertThat(List.of(texto(sheet, 0, 0), texto(sheet, 0, 1), texto(sheet, 0, 2), texto(sheet, 0, 3),
                texto(sheet, 0, 4)))
                .containsExactly("#", "Nombre", "Cuenta", "Número de cuenta", "Directo");
    }

    // protects=los gastos salen por número ascendente aunque el core los mande desordenados y el número de cuenta queda como texto de 11 dígitos; fails_when=se respeta el orden de entrada o el número pasa a numérico y Excel lo muestra en notación científica; no_claim=no prueba qué gastos devuelve el core
    @Test
    void generate_sortsByIdAndKeepsTheNumeroDeCuentaAsText() throws IOException {
        when(repository.findAllGastos()).thenReturn(List.of(
                gasto(30L, "Fotocopias", "10101010001", 0),
                gasto(5L, "Librería", "10101010002", 1)));
        when(repository.findNombresCuentas()).thenReturn(Map.of());

        XSSFSheet sheet = hoja(useCase.generate());

        assertThat(sheet.getRow(1).getCell(0).getNumericCellValue()).isEqualTo(5.0);
        assertThat(sheet.getRow(2).getCell(0).getNumericCellValue()).isEqualTo(30.0);
        assertThat(texto(sheet, 1, 1)).isEqualTo("Librería");
        assertThat(sheet.getRow(1).getCell(3).getCellType()).isEqualTo(CellType.STRING);
        assertThat(texto(sheet, 1, 3)).isEqualTo("10101010002");
    }

    // protects=el nombre de la cuenta sale aunque el core mande el número con otra escala (10101010001.00) y queda vacío si el gasto no tiene cuenta o la cuenta no está en el plan; fails_when=la cuenta sale vacía por una diferencia de escala o aparece "null"; no_claim=no prueba que el plan esté completo
    @Test
    void generate_resolvesTheCuentaNameIgnoringScale() throws IOException {
        when(repository.findAllGastos()).thenReturn(List.of(
                gasto(1L, "Con cuenta", "10101010001", 0),
                gasto(2L, "Sin cuenta", null, 0),
                gasto(3L, "Cuenta desconocida", "10101099999", 0)));
        when(repository.findNombresCuentas()).thenReturn(Map.of(new BigDecimal("10101010001.00"), "Caja"));

        XSSFSheet sheet = hoja(useCase.generate());

        assertThat(List.of(texto(sheet, 1, 2), texto(sheet, 2, 2), texto(sheet, 3, 2)))
                .containsExactly("Caja", "", "");
        assertThat(List.of(texto(sheet, 2, 3), texto(sheet, 3, 3))).containsExactly("", "10101099999");
    }

    // protects=directo sale como Sí/No y vacío si el core no lo informa; fails_when=se muestran 1/0 o "null", o un dato ausente se lee como "No"; no_claim=no prueba qué significa directo para compras
    @Test
    void generate_rendersDirectoAsSiNo() throws IOException {
        when(repository.findAllGastos()).thenReturn(List.of(
                gasto(1L, "Directo", null, 1),
                gasto(2L, "No directo", null, 0),
                gasto(3L, "Sin dato", null, null)));
        when(repository.findNombresCuentas()).thenReturn(Map.of());

        XSSFSheet sheet = hoja(useCase.generate());

        assertThat(List.of(texto(sheet, 1, 4), texto(sheet, 2, 4), texto(sheet, 3, 4)))
                .containsExactly("Sí", "No", "");
    }

    // protects=la fila de títulos queda fija y con filtro sobre todos los datos; fails_when=falta el filtro, no abarca las filas o los títulos se pierden al bajar; no_claim=no prueba el filtro desde la pantalla
    @Test
    void generate_freezesTheHeaderAndAddsAnAutoFilter() throws IOException {
        when(repository.findAllGastos()).thenReturn(List.of(gasto(1L, "A", null, 0), gasto(2L, "B", null, 0)));
        when(repository.findNombresCuentas()).thenReturn(Map.of());

        XSSFSheet sheet = hoja(useCase.generate());

        var panel = sheet.getCTWorksheet().getSheetViews().getSheetViewArray(0).getPane();
        assertThat(panel.getYSplit()).isEqualTo(1.0);
        assertThat(sheet.getCTWorksheet().getAutoFilter().getRef()).isEqualTo("A1:E3");
    }
}