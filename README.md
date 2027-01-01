
# UM.tesoreria.report-service

[![Java](https://img.shields.io/badge/Java-25-blue)](https://www.java.com/)
[![Version](https://img.shields.io/badge/Version-0.24.0-blue)](https://github.com/UM-services/UM.tesoreria.report-service)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-brightgreen)](https://spring.io/projects/spring-boot)
[![Spring Security](https://img.shields.io/badge/Spring%20Security-OAuth2%20JWT-6DB33F)](https://spring.io/projects/spring-security)
[![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2026.0.0-brightgreen)](https://spring.io/projects/spring-cloud)
[![OpenFeign](https://img.shields.io/badge/OpenFeign-integraci%C3%B3n%20core-green)](https://spring.io/projects/spring-cloud-openfeign)
[![SpringDoc OpenAPI](https://img.shields.io/badge/SpringDoc%20OpenAPI-3.3.0-blue)](https://springdoc.org/)
[![Apache POI](https://img.shields.io/badge/Apache%20POI-6.0.0-red)](https://poi.apache.org/)
[![OpenPDF](https://img.shields.io/badge/OpenPDF-4.0.0-red)](https://github.com/LibrePDF/OpenPDF)
[![Lombok](https://img.shields.io/badge/Lombok-1.18.48-pink)](https://projectlombok.org/)
[![Maven](https://img.shields.io/badge/Maven-3-orange)](https://maven.apache.org/)
[![Consul](https://img.shields.io/badge/Consul-service%20discovery-orange)](https://developer.hashicorp.com/consul)
[![JUnit](https://img.shields.io/badge/JUnit-6.0.3-green)](https://junit.org/)
[![Docker](https://img.shields.io/badge/Docker-container-blue)](https://www.docker.com/)
[![GitHub Actions](https://img.shields.io/badge/GitHub%20Actions-CI-blue)](https://github.com/features/actions)

## Estado del Proyecto

[![UM.tesoreria.report-service CI](https://github.com/UM-services/UM.tesoreria.report-service/actions/workflows/maven.yml/badge.svg)](https://github.com/UM-services/UM.tesoreria.report-service/actions/workflows/maven.yml)

Servicio de generación de reportes y documentos para UM Tesorería. Este microservicio se encarga de la generación de reportes Excel y PDF, integración con servicios core de Tesorería y la gestión de documentos relacionados.


## Características Principales

- Generación de reportes Excel de chequeras y planillas (incluye columnas HPUM, Beca e ID Mercado Pago)
- Generación de planillas de detalle por sede (geográfica): horizontal y vertical
- Planillas de borradores abiertos por sede (geográfica): horizontal (una fila por borrador) y vertical (una fila por cuota), sin columnas de pagos
- Descarga en un ZIP de varias planillas de detalle (horizontal o vertical) para una lista de facultades y sedes, con hasta 50 destinos por pedido; el ZIP puede armarse con chequeras emitidas o con borradores abiertos
- Planillas de pagos con información de contacto (emails institucional y personal) y filtro opcional por sede (geográfica)
- Reportes PDF del módulo Contratados: contrato individual con cláusula opcional, facturas pendientes por facultad y sede, personas excluidas de acreditación y detalle de un envío acreditado
- Generación de planilla de "Lectivo Total Imputación" desde el módulo contable
- Generación de PDF "Estado de Chequera" (dos hojas: cuotas por producto con subtotales y débitos automáticos agrupados por tipo)
- Generación del PDF independiente "Materias inscriptas", con bloques por fuente, estados y tablas por curso y período
- Consolidado de emisión de chequeras por período y plazo, exportable a Excel y PDF con totales generales
- Integración con servicios core de Tesorería (Chequera, Legajo, Lectivo, Geográfica, Contable)
- Endpoints REST para descarga de reportes
- Configuración avanzada con Spring Cloud y Consul
- Documentación automática con SpringDoc OpenAPI
- Arquitectura hexagonal (puertos y adaptadores) en slices aislados: chequeras, compras, contable, contratados y recibos
- Cada slice usa sus propios clientes Feign, DTOs y read models locales; el guard `CrossSliceArchitectureGuardTest` impide imports cruzados
- Seguridad con JWT Bearer (JWKS, emisor y audiencia configurables), permisos por endpoint con `@RequierePermiso` y propagación de `Authorization` o JWT de servicio en llamadas Feign
- Diagramas de arquitectura y flujo de reportes


## Tecnologías

- Java 25
- Spring Boot 4.2.0
- Spring Cloud 2026.0.0
- Spring Security OAuth2 JOSE (`spring-security-oauth2-jose`, para validar JWT)
- Caffeine (para caché)
- SpringDoc OpenAPI 3.3.0
- Apache POI 6.0.0 (para reportes Excel)
- OpenPDF 4.0.0 (para reportes PDF)
- Lombok (para reducir código boilerplate)

## Documentación

- [Documentación del Proyecto](https://um-services.github.io/UM.tesoreria.report-service/)
- [Wiki del Proyecto](https://github.com/UM-services/UM.tesoreria.report-service/wiki)
- [Documentación de API](https://um-services.github.io/UM.tesoreria.report-service/api-documentation)
- [Guía de Desarrollo](https://um-services.github.io/UM.tesoreria.report-service/development-guide)
- [Manual de Despliegue](https://um-services.github.io/UM.tesoreria.report-service/deployment-guide)
- [Arquitectura general](docs/diagrams/arquitectura-general.mmd)
- [Generación de reportes](docs/diagrams/generacion-reporte.mmd)
- [Diagrama de Materias inscriptas](docs/diagrams/materias-inscriptas.mmd)

## Desarrollo

### Requisitos Previos

- JDK 25
- Maven 3.8.8 o superior
- Git
- Docker (opcional, para desarrollo con contenedores)

### Configuración Local

```bash
git clone https://github.com/UM-services/UM.tesoreria.report-service.git
cd UM.tesoreria.report-service
mvn clean install
```

### Ejecución

```bash
mvn spring-boot:run
```

El servicio estará disponible en `http://localhost:8080`. SpringDoc OpenAPI y Swagger UI están deshabilitados por defecto; para habilitarlos definí `APP_SWAGGER_ENABLED=true` (entonces la documentación queda en `http://localhost:8080/swagger-ui.html`).

### Desarrollo con Docker

La imagen es runtime-only: primero se compila el JAR fuera de Docker y luego se copia a la imagen.

```bash
# Compilar el JAR
mvn -DskipTests package

# Construir la imagen
docker build -t um-tesoreria-report-service .

# Ejecutar el contenedor
docker run -p 8080:8080 um-tesoreria-report-service
```

## Seguridad

La seguridad está activa por defecto (`app.security.enabled=true`) y se apoya en JWT Bearer validados contra el JWKS del core:

- `SecurityConfiguration` configura `NimbusJwtDecoder` con `app.security.jwk-set-uri` (por defecto `http://tesoreria-core-service:8092/api/tesoreria/core/auth/jwks`), emisor `app.security.issuer` (`tesoreria-core`) y audiencias `app.security.audiences` (`tesoreria,tesoreria-report-service`). El filtro `JwtAuthenticationFilter` toma los claims `roles` (como `ROLE_*`) y `authorities`, y responde `401` JSON cuando el token falta o es inválido. Solo `/actuator/health`, `/actuator/health/**` y `/error` son públicos.
- Los endpoints de reportes exigen el permiso indicado por `@RequierePermiso` en cada controller (`report.chequeras.consultar`, `report.compras.consultar`, `report.contable.consultar`, `report.contratados.consultar`, `report.recibos.consultar`). `PermisoInterceptor` consulta `PermisoEvaluator`, que pide `/permisoEfectivo/usuario/{userId}` al core (`app.core.base-url`) con un caché de 60 segundos; el rol `ROLE_SERVICE` queda exceptuado por defecto (`permitirServicio=true`).
- `FeignAuthorizationConfig` propaga el header `Authorization` de la petición entrante; si no hay petición HTTP (jobs, schedulers) o no trae token, `ServiceTokenClient` obtiene y cachea un JWT de servicio por audiencia mediante `client credentials` contra `/auth/service-token` usando `APP_SERVICE_CLIENT_ID` y `APP_SERVICE_CLIENT_SECRET`. Los destinos externos no reciben token.
- Actuator expone `health,info` con probes habilitados y sin detalles (`show-details: never`). `${APP_LOGGING:info}` controla el nivel de logs.
- En pruebas se desactiva con `app.security.enabled=false` (`src/test/resources/application.yml`).

## Contribución

1. Fork el repositorio
2. Crea una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit tus cambios (`git commit -m 'Add some AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abre un Pull Request

## Licencia

Este proyecto está licenciado bajo la Licencia MIT - ver el archivo [LICENSE](LICENSE) para más detalles.

### PDF Materias inscriptas

`GET /api/tesoreria/report/chequeras/materias/facultad/{facultadId}/tipoChequera/{tipoChequeraId}/chequeraSerie/{chequeraSerieId}/alternativa/{alternativaId}`

descarga `materias-inscriptas.pdf`. Consulta dos recursos del core: `chequera/estado/...`
para el encabezado y `materiasInscriptas/{facultadId}/{tipoChequeraId}/{chequeraSerieId}`
para los bloques académicos. La alternativa solo se usa en la consulta del encabezado.
No consulta Guaraní directamente. Conserva el orden de fuentes, cursos, períodos y materias del core.

Cada bloque muestra su fuente. Los estados sin inscripción y no disponible tienen su leyenda.
Una lista vacía muestra que la chequera no es de grado. Los estados desconocidos se muestran como
no disponible y los períodos desconocidos como sin período. Las fuentes desconocidas conservan su nombre.
Las tablas repiten las columnas al continuar en otra página. El encabezado institucional aparece una sola vez.
El PDF Estado de Chequera conserva su generador y su contenido.

Los archivos se generan en `path.reports`, en un directorio existente y con permiso de escritura.
Cada solicitud crea un archivo distinto. Si falla el generador, se elimina el archivo parcial.
El temporal completo se elimina cuando se cierra el stream de descarga, incluso si se interrumpe la transferencia.
El botón de descarga del frontend se implementa en frontend-client, fuera de este cambio.

Las pruebas automáticas usan datos ficticios. `MateriasInscriptasHttpContractTest` usa un core HTTP
simulado y overrides de URL locales; no es un E2E. Las pruebas reales se documentan aparte y no se
incluyen en la suite. No guardar respuestas ni PDFs con datos personales en el repositorio.

### Planillas de borradores abiertos

`GET /api/tesoreria/report/chequeras/planilla/detalle/borradores/facultad/{facultadId}/lectivo/{lectivoId}/geografica/{geograficaId}`

`GET /api/tesoreria/report/chequeras/planilla/detalle/borradores/vertical/facultad/{facultadId}/lectivo/{lectivoId}/geografica/{geograficaId}`

Ambas descargan `detalle-borradores.xlsx` con los borradores abiertos de la sede, consultados al core
en `/api/tesoreria/core/emision/chequera/borradores/sede/facultad/{facultadId}/lectivo/{lectivoId}/geografica/{geograficaId}`.
La planilla horizontal arma una fila por borrador (y por cuota cuando un período tiene más de un producto)
con estado, DU, apellido y nombre, facultad, sede, carrera, curso, tipo de chequera, tipo de arancel, HPUM, beca y
alternativa, más una columna por período con producto, importe original, importe borrador y vencimiento,
y los totales original/borrador. La vertical arma una fila por cuota con las mismas columnas fijas,
producto, cuota, año, mes, importe original, importe borrador, tres vencimientos y los flags pagado, baja,
compensada y bloqueada. Como un borrador todavía no tiene pagos, ninguna de las dos planillas incluye
columnas de pagos, y los importes se muestran tal como los informa el core.

### ZIP de planillas de detalle

`POST /api/tesoreria/report/chequeras/planilla/detalle/zip`

```json
{
  "lectivoId": 38,
  "formato": "HORIZONTAL",
  "origen": "CHEQUERAS",
  "destinos": [
    { "facultadId": 6, "geograficaId": 1 },
    { "facultadId": 6, "geograficaId": 2 }
  ]
}
```

Descarga `detalle-cuotas-{lectivoId}-{formato}.zip` (`application/zip`) con una planilla
`detalle-cuotas-{facultadId}-{lectivoId}-{geograficaId}.xlsx` por destino. `formato` acepta `HORIZONTAL`
o `VERTICAL` y reutiliza los generadores de la planilla de detalle. `origen` es opcional y acepta
`CHEQUERAS` (valor por defecto) o `BORRADORES`; con `BORRADORES` el ZIP se llama
`detalle-borradores-{lectivoId}-{formato}.zip` y sus entradas
`detalle-borradores-{facultadId}-{lectivoId}-{geograficaId}.xlsx`, armadas con los generadores de
borradores. `destinos` debe tener entre 1 y 50 elementos; los repetidos se deduplican. Una solicitud
inválida responde `400 Bad Request`. Los XLSX temporales se eliminan después de copiarse al ZIP, y el
ZIP se borra al terminar la descarga o si falla la generación.

### Planilla de pagos

`GET /api/tesoreria/report/chequeras/planilla/pagos/facultad/{facultadId}/tipoChequera/{tipoChequeraId}/lectivo/{lectivoId}`

`GET /api/tesoreria/report/chequeras/planilla/pagos/facultad/{facultadId}/tipoChequera/{tipoChequeraId}/lectivo/{lectivoId}/geografica/{geograficaId}`

La primera variante descarga `pagos.xlsx` con todos los pagos de la facultad, el tipo de chequera y el
lectivo; la segunda agrega el filtro de sede (`geograficaId`). Ambas piden al core la planilla ya
resuelta en `/api/tesoreria/core/chequeraPago/planilla/facultad/{facultadId}/tipoChequera/{tipoChequeraId}/lectivo/{lectivoId}/geografica/{geograficaId}`,
donde la sede `0` significa todas: por eso la variante sin sede consulta `0`. Cada fila trae facultad,
lectivo, tipo de chequera, sede, documento de la persona, `Apellido, Nombre`, `Chequera` (facultad/tipo/serie),
período `mes/año`, fecha de pago, importe pagado, tipo de pago y los emails institucional y personal;
los datos faltantes se escriben como vacío o `0`.
El archivo intermedio se llama `pagos.{facultadId}.{tipoChequeraId}.{lectivoId}.xlsx` y, cuando se usa
la variante con sede (aunque se pida `0`), `pagos.{facultadId}.{tipoChequeraId}.{lectivoId}.{geograficaId}.xlsx`;
la descarga siempre se sirve como `pagos.xlsx`.

### Reportes de contratados

`GET /api/tesoreria/report/contratados/contrato/{contratoId}/{clausula}`

`GET /api/tesoreria/report/contratados/facturas/pendientes/{facultadId}/{geograficaId}`

`GET /api/tesoreria/report/contratados/excluidos`

`GET /api/tesoreria/report/contratados/envios/{fecha}/{envio}`

Descargas en PDF del módulo Contratados. La primera emite `contrato-{contratoId}.pdf` con la constancia de
datos del contrato: contratado, documento (`personaId / documentoId`), CUIT, domicilio, unidad académica,
sede, cargo, vigencia, meses, primer vencimiento y canon mensual y total en números y letras, más los
espacios de firma; cuando `clausula` vale `1` agrega una cláusula adicional. El cuerpo legal del contrato
no está en el código (la plantilla Crystal `rptContrato.rpt` lo guarda comprimido), así que el PDF emite la
constancia de datos y queda pendiente transcribir el texto legal desde la plantilla institucional.

Las otras tres descargan `contratados-pendientes.pdf` (A4 horizontal, una fila por factura pendiente con orden,
apellido y nombre, desde, hasta, comprobante, fecha, importe y lugar, más el total),
`contratados-excluidos.pdf` (A4 vertical, documento, apellido y nombre y total pendiente de las personas
excluidas de acreditación) y `contratados-envio-{envio}.pdf` (A4 vertical, facturas del envío acreditado con
orden, apellido y nombre, comprobante, fecha, importe y CBU, más el total acreditado). Los datos salen del
core (`/api/tesoreria/core`) con rutas por path variable; los nulos se escriben como vacío, `0` o `—`, y
fechas e importes usan formato es-AR. Los archivos se generan en `path.reports` con nombre único y se
eliminan al cerrarse la descarga.

### Consolidado de emisión de chequeras

`GET /api/tesoreria/report/chequeras/consolidado/{anho}/{mes}/{plazo}/xlsx`

`GET /api/tesoreria/report/chequeras/consolidado/{anho}/{mes}/{plazo}/pdf`

Ambas variantes exportan el consolidado de emisión de chequeras de un período de emisión (`mes`/`anho`)
y un `plazo` en días. La primera descarga `consolidado-emision.xlsx` (hoja «Consolidado», con panel
congelado, filtro en la fila de títulos y una fila `TOTAL`) y la segunda `consolidado-emision.pdf`
(A4 horizontal, con pie de página «Hoja: n»). El consolidado no se calcula en este servicio: se pide ya
agregado al core en
`/api/tesoreria/core/consultas/chequeras/consolidado/{anho}/{mes}/{plazo}` y se exporta en el
orden en que lo entrega el core (agrupado por facultad, lectivo, tipo de chequera y sede).

Las columnas son `Facultad`, `Lectivo`, `Tipo`, `Sede`, `Emit` (chequeras emitidas), `Total Emit`,
`Cobr` (chequeras cobradas) y `Total Cobr`. El encabezado muestra «UNIVERSIDAD DE MENDOZA», el título,
el período `MM/aaaa` y el plazo en días; en el PDF los nombres de facultad, lectivo y tipo se escriben
solo en la primera fila de cada grupo. Los totales generales se calculan sumando las filas (los valores
nulos cuentan como `0`) y, si el core no devuelve filas, el PDF informa «Sin cuotas para el período y
plazo indicados.» y el Excel emite solo el encabezado y el `TOTAL`. Los importes se escriben con dos
decimales y los archivos se generan en `path.reports` con nombre único, eliminándose al cerrarse la
descarga.
