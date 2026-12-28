package um.tesoreria.report.hexagonal.contable.domain.ports.out;

public interface LectivoNombreRepository {
    String findNombreByLectivoId(Integer lectivoId);
}
