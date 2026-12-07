package um.tesoreria.report.hexagonal.compras.domain.ports.in;

public interface GenerateGastosExcelUseCase {

    /** Devuelve el contenido de un {@code .xlsx} con todos los gastos, ordenados por número. */
    byte[] generate();
}