package um.tesoreria.report.architecture;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Guardrail de la política de dependencias entre slices de tesoreria-report:
 *
 * <ul>
 *   <li>{@code domain/} sólo importa {@code java.*}, Lombok y su propio dominio.</li>
 *   <li>{@code application/} nunca importa otro slice ni paquetes raíz ({@code util}, {@code configuration});
 *       únicamente su propio slice y librerías de framework/reportes.</li>
 *   <li>{@code infrastructure/} sólo puede importar otro slice a través de su puerto público
 *       ({@code domain.ports.in}); nunca clientes, DTOs, modelos, mappers ni servicios de otro slice.</li>
 *   <li>Los controllers no importan entidades JPA.</li>
 *   <li>No se agregan anotaciones {@code @Query} ni {@code @EntityGraph}.</li>
 * </ul>
 *
 * <p>La deuda previa queda fijada en allowlists shrink-only en
 * {@code src/test/resources/architecture/}. Hoy están en cero.</p>
 */
class CrossSliceArchitectureGuardTest {

    private static final Path MAIN_JAVA_ROOT = Path.of(System.getProperty("user.dir"), "src/main/java");
    private static final Path HEXAGONAL_ROOT = MAIN_JAVA_ROOT.resolve("um/tesoreria/report/hexagonal");
    private static final Path BASELINE_DIR = Path.of(System.getProperty("user.dir"), "src/test/resources/architecture");
    private static final String HEXAGONAL_PACKAGE = "um.tesoreria.report.hexagonal.";
    private static final Pattern IMPORT_PATTERN = Pattern.compile("^import\\s+(?:static\\s+)?([\\w.*]+);", Pattern.MULTILINE);
    private static final Set<String> LAYERS = Set.of("domain", "application", "infrastructure");

    @Test
    void noHayDependenciasCruzadasNiImportsDePaquetesRaizNoPermitidos() throws IOException {
        Set<String> current = crossSliceViolations();
        assertBaseline("cross-slice-baseline.txt", current,
                "Imports cruzados o de capa/paquete raíz no permitidos. Resolvé con un puerto y adaptador "
                        + "propios del slice (cliente Feign y read models locales), o consumí sólo el domain.ports.in "
                        + "del slice dueño.");
    }

    @Test
    void todosLosArchivosHexagonalesPertenecenAUnaCapaReconocida() throws IOException {
        Set<String> invalidos = new LinkedHashSet<>();
        for (Path file : javaFiles(HEXAGONAL_ROOT)) {
            Path relative = HEXAGONAL_ROOT.relativize(file);
            if (layerOf(parts(relative)) == null) {
                invalidos.add(relative.toString().replace('\\', '/'));
            }
        }
        assertThat(invalidos)
                .withFailMessage("Archivos bajo hexagonal fuera de domain/application/infrastructure: %s", invalidos)
                .isEmpty();
    }

    @Test
    void controllersHexagonalesNoImportanEntidades() throws IOException {
        Set<String> current = controllerEntityViolations();
        assertBaseline("controller-entity-baseline.txt", current,
                "Controllers con imports de entidades JPA. Exponé DTOs propios del slice.");
    }

    @Test
    void noSeAgreganAnotacionesQuery() throws IOException {
        Set<String> current = annotatedFiles(MAIN_JAVA_ROOT, "Query");
        assertBaseline("query-annotation-baseline.txt", current,
                "Archivos con @Query. Usá consultas derivadas, Criteria API o clientes del core.");
    }

    @Test
    void noSeAgreganAnotacionesEntityGraph() throws IOException {
        Set<String> current = new LinkedHashSet<>();
        for (Path file : javaFiles(MAIN_JAVA_ROOT)) {
            boolean hasAnnotation = Files.readAllLines(file).stream()
                    .anyMatch(line -> line.trim().matches("^@(?:[\\w]+\\.)*EntityGraph\\b.*"));
            if (hasAnnotation) {
                current.add(MAIN_JAVA_ROOT.relativize(file).toString().replace('\\', '/'));
            }
        }
        assertBaseline("entity-graph-baseline.txt", current,
                "No se permiten @EntityGraph.");
    }

    private void assertBaseline(String baselineFile, Set<String> current, String message) throws IOException {
        Set<String> baseline = readBaseline(baselineFile);

        List<String> nuevos = current.stream()
                .filter(path -> !baseline.contains(path))
                .sorted()
                .toList();
        assertThat(nuevos)
                .withFailMessage(() -> """
                        %s
                        Archivos nuevos:
                        %s
                        Actualizá la implementación; no agregues entradas a %s.""".formatted(
                        message, String.join("\n", nuevos), baselineFile))
                .isEmpty();

        List<String> obsoletos = baseline.stream()
                .filter(path -> !current.contains(path))
                .sorted()
                .toList();
        assertThat(obsoletos)
                .withFailMessage(() -> """
                        La baseline %s tiene entradas que ya no violan la regla (archivo limpio o eliminado):
                        %s
                        Quitalas de src/test/resources/architecture/%s.""".formatted(
                        baselineFile, String.join("\n", obsoletos), baselineFile))
                .isEmpty();
    }

    private Set<String> crossSliceViolations() throws IOException {
        Set<String> violations = new LinkedHashSet<>();
        for (Path file : javaFiles(HEXAGONAL_ROOT)) {
            Path relative = HEXAGONAL_ROOT.relativize(file);
            List<String> parts = parts(relative);
            String layer = layerOf(parts);
            if (layer == null) {
                continue;
            }
            String slice = sliceOf(parts);
            String ownPackage = HEXAGONAL_PACKAGE + slice;
            for (String imported : imports(file)) {
                if (isForbiddenImport(layer, ownPackage, imported)) {
                    violations.add(relative.toString().replace('\\', '/'));
                    break;
                }
            }
        }
        return violations;
    }

    private boolean isForbiddenImport(String layer, String ownPackage, String imported) {
        return switch (layer) {
            case "domain" -> !(imported.startsWith("java.")
                    || imported.startsWith("lombok.")
                    || imported.startsWith(ownPackage + ".domain."));
            case "application" -> {
                if (imported.startsWith("um.tesoreria.report.")) {
                    yield !imported.startsWith(ownPackage + ".");
                }
                yield false;
            }
            case "infrastructure" -> isForbiddenInfrastructureImport(ownPackage, imported);
            default -> false;
        };
    }

    private boolean isForbiddenInfrastructureImport(String ownPackage, String imported) {
        if (imported.startsWith(ownPackage + ".")) {
            return false;
        }
        if (!imported.startsWith("um.tesoreria.report.")) {
            return false;
        }
        if (imported.startsWith("um.tesoreria.report.configuration.")
                || imported.startsWith("um.tesoreria.report.util.")) {
            return false;
        }
        if (imported.startsWith(HEXAGONAL_PACKAGE)) {
            String rest = imported.substring(HEXAGONAL_PACKAGE.length());
            return !rest.contains(".domain.ports.in.");
        }
        return true;
    }

    private Set<String> controllerEntityViolations() throws IOException {
        Set<String> violations = new LinkedHashSet<>();
        for (Path file : javaFiles(HEXAGONAL_ROOT)) {
            Path relative = HEXAGONAL_ROOT.relativize(file);
            List<String> parts = parts(relative);
            if (!relative.getFileName().toString().endsWith("Controller.java")
                    || !parts.contains("infrastructure")
                    || !parts.contains("web")
                    || !parts.contains("controller")) {
                continue;
            }
            for (String imported : imports(file)) {
                if (imported.contains(".infrastructure.persistence.entity.")
                        || imported.startsWith("um.tesoreria.report.model.")) {
                    violations.add(relative.toString().replace('\\', '/'));
                    break;
                }
            }
        }
        return violations;
    }

    private Set<String> annotatedFiles(Path root, String annotation) throws IOException {
        Set<String> files = new LinkedHashSet<>();
        Pattern pattern = Pattern.compile("^@(?:[\\w]+\\.)*" + annotation + "\\b.*");
        for (Path file : javaFiles(root)) {
            boolean found = Files.readAllLines(file).stream()
                    .anyMatch(line -> pattern.matcher(line.trim()).matches());
            if (found) {
                files.add(root.relativize(file).toString().replace('\\', '/'));
            }
        }
        return files;
    }

    private Set<String> readBaseline(String file) throws IOException {
        Set<String> entries = new LinkedHashSet<>();
        for (String line : Files.readAllLines(BASELINE_DIR.resolve(file))) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                entries.add(trimmed);
            }
        }
        return entries;
    }

    private Set<String> imports(Path file) throws IOException {
        Set<String> imports = new LinkedHashSet<>();
        Matcher matcher = IMPORT_PATTERN.matcher(Files.readString(file));
        while (matcher.find()) {
            imports.add(matcher.group(1));
        }
        return imports;
    }

    private List<Path> javaFiles(Path root) throws IOException {
        if (!Files.isDirectory(root)) {
            return List.of();
        }
        try (var stream = Files.walk(root)) {
            return stream.filter(path -> path.toString().endsWith(".java")).sorted().toList();
        }
    }

    private List<String> parts(Path relative) {
        List<String> parts = new ArrayList<>();
        for (Path part : relative) {
            parts.add(part.toString());
        }
        return parts;
    }

    private int firstLayerIndex(List<String> parts) {
        for (int i = 0; i < parts.size(); i++) {
            if (LAYERS.contains(parts.get(i))) {
                return i;
            }
        }
        return -1;
    }

    private String layerOf(List<String> parts) {
        int index = firstLayerIndex(parts);
        return index < 0 ? null : parts.get(index);
    }

    private String sliceOf(List<String> parts) {
        int index = firstLayerIndex(parts);
        if (index <= 0) {
            return index == 0 ? parts.getFirst() : "";
        }
        return String.join(".", parts.subList(0, index));
    }
}
