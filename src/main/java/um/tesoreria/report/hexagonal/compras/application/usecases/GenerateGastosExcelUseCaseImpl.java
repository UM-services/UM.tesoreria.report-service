package um.tesoreria.report.hexagonal.compras.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;
import um.tesoreria.report.hexagonal.compras.domain.model.Gasto;
import um.tesoreria.report.hexagonal.compras.domain.ports.in.GenerateGastosExcelUseCase;
import um.tesoreria.report.hexagonal.compras.domain.ports.out.GastoRepository;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Arma el Excel de gastos con lo que informa el core: número, nombre, cuenta (nombre y número) y si es directo.
 * No calcula ni valida nada; solo ordena por número y presenta.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class GenerateGastosExcelUseCaseImpl implements GenerateGastosExcelUseCase {

    static final String HOJA = "Gastos";
    static final String[] ENCABEZADOS = {"#", "Nombre", "Cuenta", "Número de cuenta", "Directo"};
    // Ancho en caracteres de cada columna; fijo para no depender de las fuentes del servidor (autoSizeColumn).
    private static final int[] ANCHOS = {10, 60, 50, 18, 10};

    private final GastoRepository repository;

    @Override
    public byte[] generate() {
        log.debug("Processing GenerateGastosExcelUseCaseImpl.generate");
        List<Gasto> gastos = repository.findAllGastos().stream()
                .sorted(Comparator.comparing(Gasto::articuloId, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
        Map<BigDecimal, String> cuentas = normalizar(repository.findNombresCuentas());

        try (Workbook book = new XSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            CellStyle negrita = book.createCellStyle();
            Font font = book.createFont();
            font.setBold(true);
            negrita.setFont(font);

            Sheet sheet = book.createSheet(HOJA);
            Row encabezado = sheet.createRow(0);
            for (int i = 0; i < ENCABEZADOS.length; i++) {
                Cell cell = encabezado.createCell(i);
                cell.setCellValue(ENCABEZADOS[i]);
                cell.setCellStyle(negrita);
                sheet.setColumnWidth(i, ANCHOS[i] * 256);
            }

            int fila = 1;
            for (Gasto gasto : gastos) {
                Row row = sheet.createRow(fila++);
                if (gasto.articuloId() != null) {
                    row.createCell(0).setCellValue(gasto.articuloId());
                }
                row.createCell(1).setCellValue(gasto.nombre() == null ? "" : gasto.nombre());
                row.createCell(2).setCellValue(nombreCuenta(gasto, cuentas));
                // El número va como texto: son 11 dígitos y Excel los pasaría a notación científica.
                row.createCell(3).setCellValue(gasto.numeroCuenta() == null ? "" : gasto.numeroCuenta().toPlainString());
                row.createCell(4).setCellValue(siNo(gasto.directo()));
            }

            sheet.createFreezePane(0, 1);
            sheet.setAutoFilter(new CellRangeAddress(0, Math.max(fila - 1, 0), 0, ENCABEZADOS.length - 1));

            book.write(output);
            return output.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo generar el Excel de gastos", e);
        }
    }

    private static String nombreCuenta(Gasto gasto, Map<BigDecimal, String> cuentas) {
        if (gasto.numeroCuenta() == null) {
            return "";
        }
        String nombre = cuentas.get(gasto.numeroCuenta().stripTrailingZeros());
        return nombre != null ? nombre : "";
    }

    /** Quita ceros finales de las claves: 10101010000 y 10101010000.00 son la misma cuenta aunque BigDecimal.equals los distinga. */
    private static Map<BigDecimal, String> normalizar(Map<BigDecimal, String> cuentas) {
        Map<BigDecimal, String> normalizado = new HashMap<>();
        cuentas.forEach((numero, nombre) -> normalizado.put(numero.stripTrailingZeros(), nombre));
        return normalizado;
    }

    private static String siNo(Byte valor) {
        if (valor == null) {
            return "";
        }
        return valor == 0 ? "No" : "Sí";
    }
}