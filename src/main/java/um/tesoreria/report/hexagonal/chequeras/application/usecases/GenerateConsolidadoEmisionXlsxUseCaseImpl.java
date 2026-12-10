package um.tesoreria.report.hexagonal.chequeras.application.usecases;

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
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import um.tesoreria.report.hexagonal.chequeras.domain.model.ConsolidadoEmision;
import um.tesoreria.report.hexagonal.chequeras.domain.ports.in.GenerateConsolidadoEmisionXlsxUseCase;
import um.tesoreria.report.hexagonal.chequeras.domain.ports.out.ConsolidadoEmisionRepository;

import java.io.File;
import java.io.FileOutputStream;
import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class GenerateConsolidadoEmisionXlsxUseCaseImpl implements GenerateConsolidadoEmisionXlsxUseCase {

    static final String HOJA = "Consolidado";
    static final int FILA_ENCABEZADO = 4;
    static final String[] ENCABEZADOS = {"Facultad", "Lectivo", "Tipo", "Sede", "Emit", "Total Emit", "Cobr",
            "Total Cobr"};
    private static final int[] ANCHOS = {34, 18, 24, 22, 10, 16, 10, 16};

    private final Environment environment;
    private final ConsolidadoEmisionRepository repository;

    @Override
    public String generate(Integer anho, Integer mes, Integer plazo) {
        log.debug("Processing GenerateConsolidadoEmisionXlsxUseCaseImpl.generate");
        ConsolidadoEmision consolidado = repository.consultar(anho, mes, plazo);

        String path = environment.getProperty("path.reports", "/tmp/");
        String filename = path + "consolidado-emision-" + anho + "-" + mes + "-" + plazo + "-"
                + System.currentTimeMillis() + ".xlsx";

        try (Workbook book = new XSSFWorkbook(); FileOutputStream output = new FileOutputStream(filename)) {
            CellStyle negrita = negrita(book);
            CellStyle importe = importe(book);
            CellStyle importeNegrita = importeNegrita(book);

            Sheet sheet = book.createSheet(HOJA);
            titulo(sheet, book, negrita, consolidado);

            Row encabezado = sheet.createRow(FILA_ENCABEZADO);
            for (int i = 0; i < ENCABEZADOS.length; i++) {
                Cell cell = encabezado.createCell(i);
                cell.setCellValue(ENCABEZADOS[i]);
                cell.setCellStyle(negrita);
                sheet.setColumnWidth(i, ANCHOS[i] * 256);
            }

            int fila = FILA_ENCABEZADO;
            for (ConsolidadoEmision.Fila item : consolidado.filas()) {
                Row row = sheet.createRow(++fila);
                texto(row, 0, item.facultadNombre(), null);
                texto(row, 1, item.lectivoNombre(), null);
                texto(row, 2, item.tipoChequeraNombre(), null);
                texto(row, 3, item.geograficaNombre(), null);
                entero(row, 4, item.emitidas(), null);
                numero(row, 5, item.totalEmitido(), importe);
                entero(row, 6, item.cobradas(), null);
                numero(row, 7, item.totalCobrado(), importe);
            }

            Row total = sheet.createRow(fila + 2);
            texto(total, 0, "TOTAL", negrita);
            entero(total, 4, consolidado.totalEmitidas(), negrita);
            numero(total, 5, consolidado.totalEmitido(), importeNegrita);
            entero(total, 6, consolidado.totalCobradas(), negrita);
            numero(total, 7, consolidado.totalCobrado(), importeNegrita);

            sheet.createFreezePane(0, FILA_ENCABEZADO + 1);
            sheet.setAutoFilter(new CellRangeAddress(FILA_ENCABEZADO, fila, 0, ENCABEZADOS.length - 1));

            book.write(output);
            return filename;
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo generar el consolidado de emisión", e);
        }
    }

    private void titulo(Sheet sheet, Workbook book, CellStyle negrita, ConsolidadoEmision consolidado) {
        Row universidad = sheet.createRow(0);
        texto(universidad, 0, "UNIVERSIDAD DE MENDOZA", negrita);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, ENCABEZADOS.length - 1));

        Row titulo = sheet.createRow(1);
        texto(titulo, 0, "Consolidado de Emisión de Chequeras", negrita);
        sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, ENCABEZADOS.length - 1));

        Row periodo = sheet.createRow(2);
        texto(periodo, 0, "Período: " + String.format("%02d/%d", consolidado.mes(), consolidado.anho()), null);
        texto(periodo, 2, "Plazo: " + consolidado.plazo() + " días", null);
    }

    private CellStyle negrita(Workbook book) {
        CellStyle style = book.createCellStyle();
        Font font = book.createFont();
        font.setBold(true);
        style.setFont(font);
        return style;
    }

    private CellStyle importe(Workbook book) {
        CellStyle style = book.createCellStyle();
        style.setDataFormat(book.createDataFormat().getFormat("#,##0.00"));
        return style;
    }

    private CellStyle importeNegrita(Workbook book) {
        CellStyle style = importe(book);
        Font font = book.createFont();
        font.setBold(true);
        style.setFont(font);
        return style;
    }

    private void texto(Row row, int columna, String valor, CellStyle style) {
        Cell cell = row.createCell(columna);
        cell.setCellValue(valor == null ? "" : valor);
        if (style != null) {
            cell.setCellStyle(style);
        }
    }

    private void entero(Row row, int columna, Long valor, CellStyle style) {
        Cell cell = row.createCell(columna);
        cell.setCellValue(valor == null ? 0 : valor);
        if (style != null) {
            cell.setCellStyle(style);
        }
    }

    private void numero(Row row, int columna, BigDecimal valor, CellStyle style) {
        Cell cell = row.createCell(columna);
        cell.setCellValue(valor == null ? 0 : valor.doubleValue());
        cell.setCellStyle(style);
    }

}
