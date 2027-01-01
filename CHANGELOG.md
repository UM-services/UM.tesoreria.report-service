# Changelog

Todos los cambios notables en este proyecto serán documentados en este archivo.

El formato está basado en [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
y este proyecto adhiere a [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [0.24.0] - 2027-01-01

### Added

- **feat(security):** seguridad JWT Bearer con `SecurityConfiguration` (`NimbusJwtDecoder` contra `app.security.jwk-set-uri`, emisor `app.security.issuer` y audiencias configurables `app.security.audiences`, por defecto `tesoreria,tesoreria-report-service`) y `JwtAuthenticationFilter`, que extrae `roles` y `authorities` del JWT y devuelve `401` JSON si falta o es inválido. Solo `/actuator/health`, `/actuator/health/**` y `/error` quedan públicos. La seguridad se activa por defecto (`app.security.enabled`, `matchIfMissing=true`) y se desactiva en tests con `src/test/resources/application.yml`.
- **feat(security):** `@RequierePermiso` aplicado en los controllers de los cinco slices con las claves `report.chequeras.consultar`, `report.compras.consultar`, `report.contable.consultar` (Contable, Mayor, PlanCuentas y Comprobante), `report.contratados.consultar` y `report.recibos.consultar`. `PermisoInterceptor` + `PermisoEvaluator` consultan `/permisoEfectivo/usuario/{userId}` en el core con caché de 60 segundos; `ROLE_SERVICE` omite el chequeo mientras `permitirServicio` sea `true`.
- **feat(security):** `FeignAuthorizationConfig` reenvía el header `Authorization` de la petición entrante en llamadas Feign; sin contexto HTTP, `ServiceTokenClient` obtiene y cachea JWT de servicio por audiencia (`client credentials` en `/auth/service-token` con `APP_SERVICE_CLIENT_ID`/`APP_SERVICE_CLIENT_SECRET`), sin emitir token para destinos externos.
- **deps:** dependencia `spring-security-oauth2-jose` en `pom.xml`.

### Changed

- **config:** `bootstrap.yml` toma `app.logging` de `${APP_LOGGING:info}`, habilita probes de Actuator y expone solo `health,info` sin detalles (`show-details: never`); SpringDoc api-docs y Swagger UI quedan deshabilitados por defecto y controlados por `APP_SWAGGER_ENABLED`.
- **docs:** `README.md` documenta seguridad, variables de entorno y Swagger opt-in; los diagramas Mermaid reflejan la capa de seguridad y `generate-docs.yml` incluye el diagrama de materias inscriptas en el visor.

## [0.23.2] - 2026-12-28

### Added

- **test(architecture):** `CrossSliceArchitectureGuardTest` con allowlists shrink-only en `src/test/resources/architecture/` (hoy en cero) para imports cruzados entre slices, capas no reconocidas, imports de entidades en controllers, `@Query` y `@EntityGraph`. El guard admite que `infrastructure` consuma únicamente `domain.ports.in` del slice dueño y permite `configuration`/`util` como paquetes transversales de infraestructura.
- **test:** `ContableMapperTest`, `FeignLectivoTotalImputacionRepositoryAdapterTest`, `FeignLectivoNombreRepositoryAdapterTest` y `GenerateLectivoTotalImputacionReportUseCaseImplTest`; se actualizaron `FeignGastoRepositoryAdapterTest` y `FeignRecibosRepositoryAdapterTest` (incluye mapeo de chequeras y nombres de cuenta nulos).

### Changed

- **refactor(hexagonal):** eliminados los 14 imports cross-slice de `tesoreria-report`:
  - `compras`: `CuentaGastoClient` y `CuentaGastoDto` propios reemplazan el uso de `CuentaClient` de `contable` en `FeignGastoRepositoryAdapter`.
  - `contable`: read models locales `Facultad`, `Lectivo`, `Producto`, `TipoChequera` y `Geografica`; DTOs locales para `LectivoTotalImputacionDto`; `ContableMapper` mapea sin depender de `ChequerasMapper`; `GenerateLectivoTotalImputacionReportUseCaseImpl` consume el puerto local `LectivoNombreRepository`, implementado por `FeignLectivoNombreRepositoryAdapter` con `LectivoReporteClient`.
  - `recibos`: `ReciboChequeraSerieClient`, `ReciboChequeraPagoClient` y DTOs parciales locales reemplazan los clientes/DTOs de `chequeras` en `FeignRecibosRepositoryAdapter`.
- **refactor(domain):** eliminado `util/Jsonifier` y los métodos `jsonify()` de modelos de dominio y DTOs de chequeras; los logs de debug usan datos acotados (`chequeraSerieId`, `chequeraCuotaId`, `chequeraPagoId`, conteos) sin serializar objetos completos.
- **docs:** actualizados `docs/diagrams/arquitectura-general.mmd` y `docs/diagrams/generacion-reporte.mmd` con los cinco slices, sus adaptadores/clientes locales y el flujo de compras, contable y recibos; `README.md` documenta la arquitectura aislada y el guard.
- **build:** `Dockerfile` pasa a ser runtime-only (sin etapa Maven) y copia el JAR compilado fuera de Docker; se agrega `.dockerignore` para acotar el contexto de build. `pom.xml` parametriza `surefire.forkCount` (1 por defecto; CI usa 2).
- **ci:** los workflows de publicación descargan el JAR generado por el job de verificación y usan `actions/upload-artifact@v7` / `actions/download-artifact@v8`; `generate-docs` actualiza `actions/upload-pages-artifact@v5`.

### Tests

- `mvn clean test`: 126 tests, 0 failures, 0 errors, 0 skipped. Los tres diagramas Mermaid se validaron con `mmdc` (SVG generado).

## [0.23.1] - 2026-12-14

### Changed

- **chore:** Actualización de Spring Boot de 4.1.2 a 4.2.0 (`spring-boot-starter-parent`)
- **chore:** Actualización de Spring Cloud de 2025.1.4 a 2026.0.0 (`spring-cloud.version`)
- **chore:** Actualización de SpringDoc OpenAPI de 3.1.1 a 3.3.0 (`springdoc-openapi-starter-webmvc-ui`)
- **chore:** Actualización de OpenPDF de 3.0.5 a 4.0.0
- **chore:** Actualización de JaCoCo de 0.8.15 a 0.8.16 (`jacoco-maven-plugin`)
- **chore:** Se eliminan las entradas de `dependencyManagement` de `commons-lang3` (3.21.0) y `commons-fileupload` (1.6.0)
- **chore:** `Jsonifier` y las pruebas de chequeras usan Jackson 3 (`tools.jackson.*`); se desactiva `DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES` para conservar el comportamiento ante valores nulos en primitivos
- **chore:** Actualización de versión a `0.23.1`

## [0.23.0] - 2026-12-10

### Added

- **feat(chequeras)**: consolidado de emisión de chequeras por período y plazo, exportable a Excel y PDF: `GET /api/tesoreria/report/chequeras/consolidado/{anho}/{mes}/{plazo}/xlsx` descarga `consolidado-emision.xlsx` (hoja «Consolidado» con panel congelado, filtro en la fila de títulos y fila `TOTAL`) y `GET /api/tesoreria/report/chequeras/consolidado/{anho}/{mes}/{plazo}/pdf` descarga `consolidado-emision.pdf` (A4 horizontal, agrupado por facultad, lectivo y tipo, con pie «Hoja: n»). Columnas: `Facultad`, `Lectivo`, `Tipo`, `Sede`, `Emit`, `Total Emit`, `Cobr` y `Total Cobr`; el encabezado informa «UNIVERSIDAD DE MENDOZA», el período `MM/aaaa` y el plazo en días.
- El consolidado no se calcula en el servicio: `ConsolidadoEmisionClient` (`@FeignClient` con `contextId = "consolidadoEmisionClient"` y `path = "/api/tesoreria/core/consultas/chequeras/consolidado"`) lo pide agregado al core y `FeignConsolidadoEmisionRepositoryAdapter` lo mapea al modelo `ConsolidadoEmision`; los totales generales suman las filas y los valores nulos cuentan como `0`. El PDF informa «Sin cuotas para el período y plazo indicados.» cuando no hay filas.
- Nuevos puertos `GenerateConsolidadoEmisionXlsxUseCase` y `GenerateConsolidadoEmisionPdfUseCase`, salidas `ConsolidadoEmisionRepository` y `ConsolidadoEmisionPdfGenerator`, generador `OpenPdfConsolidadoEmisionPdfGenerator` y casos de uso `GenerateConsolidadoEmisionXlsxUseCaseImpl` y `GenerateConsolidadoEmisionPdfUseCaseImpl`; `ChequerasReportService` y `ChequerasReportController` exponen las dos descargas.

### Changed

- `OpenPdfEstadoChequeraPdfGenerator` muestra «Alternativa: —» cuando la serie legacy informa alternativa `0` o nula, en lugar de imprimir `0`.

### Tests

- test(chequeras): `GenerateConsolidadoEmisionXlsxUseCaseImplTest` (encabezado, período, plazo, ocho columnas y fila `TOTAL`), `OpenPdfConsolidadoEmisionPdfGeneratorTest` (contenido agrupado, totales y PDF sin filas) y `ChequerasConsolidadoControllerTest` (ruta, content type, nombre de descarga y borrado del temporal en XLSX y PDF).

## [0.22.0] - 2026-12-07

### Added

- **feat(compras)**: Excel de gastos: `GET /api/tesoreria/report/compras/gastos/excel` descarga `gastos.xlsx` (hoja «Gastos») con todos los gastos, ordenados por número: `#`, `Nombre`, `Cuenta` (nombre), `Número de cuenta` (como texto de 11 dígitos), `Directo` (Sí/No, vacío si el core no lo informa). Fila de títulos fija y con filtro. Slice nuevo `hexagonal/compras` con `GenerateGastosExcelUseCase`, `GastoRepository`, `FeignGastoRepositoryAdapter` y `GastosReportController`.
- `ArticuloClient` (`@FeignClient` con `contextId = "articuloClient"` y `path = "/api/tesoreria/core/articulo"`) lee `GET /` y el adaptador se queda con los artículos de tipo `gasto`; los nombres de cuenta salen de `CuentaClient` (`/api/tesoreria/core/cuenta/`).

### Tests

- test(compras): `GenerateGastosExcelUseCaseImplTest` (5: encabezados, orden y número como texto, nombre de cuenta sin depender de la escala, Sí/No, título fijo y filtro) y `FeignGastoRepositoryAdapterTest` (3: filtra por tipo, respuesta nula, nombres de cuenta).

## [0.21.0] - 2026-12-01

### Added

- **feat(contratados)**: reportes PDF del módulo Contratados (menú «Contratos» de prjGestion) bajo `/api/tesoreria/report/contratados`: `GET /contrato/{contratoId}/{clausula}` descarga `contrato-{contratoId}.pdf` con la constancia de datos del contrato —contratado, documento (`personaId / documentoId`), CUIT, domicilio, unidad académica, sede, cargo, vigencia, meses, primer vencimiento y canon mensual/total en números y letras, con los espacios de firma— y agrega una cláusula adicional cuando `clausula` vale `1`; el cuerpo legal no está en el código (la plantilla Crystal `rptContrato.rpt` lo guarda comprimido), por lo que queda pendiente transcribirlo desde la plantilla institucional.
- `GET /facturas/pendientes/{facultadId}/{geograficaId}` descarga `contratados-pendientes.pdf` (A4 horizontal) con una fila por factura pendiente —orden, apellido y nombre, desde, hasta, comprobante (descripción, prefijo y número), fecha, importe y lugar— y el total; `GET /excluidos` descarga `contratados-excluidos.pdf` (A4 vertical) con documento, apellido y nombre, total pendiente y total general de las personas excluidas de acreditación; `GET /envios/{fecha}/{envio}` descarga `contratados-envio-{envio}.pdf` (A4 vertical) con las facturas del envío acreditado —orden, apellido y nombre, comprobante, fecha, importe y CBU— y el total acreditado.
- `ContratadosClient` (`@FeignClient` con `contextId = "contratadosClient"` y `path = "/api/tesoreria/core"`) con rutas por path variable para contrato, persona, domicilio, facultad, sede, comprobante, pendientes por facultad y sede, facturas por contrato y por envío y excluidos; nuevos DTO `ContratoDto`, `ContratoFacturaDto`, `ContratoExcluidoDto`, `PersonaDto`, `DomicilioDto`, `FacultadDto`, `GeograficaDto` y `ComprobanteDto`. Si el core no devuelve el domicilio, la facultad o la sede, el contrato se emite sin ese dato.
- `ContratadosReportService` arma los PDF con OpenPDF: encabezado «UNIVERSIDAD DE MENDOZA», tablas con encabezado repetido, fecha `dd/MM/yyyy` e importes es-AR (`#,##0.00`); los valores nulos se escriben como vacío, `0` o `—`. Cada archivo se crea en `path.reports` con nombre único y se elimina al cerrarse el stream de descarga.
- Test `ContratadosReportServiceTest`: genera los cuatro PDF (contrato con cláusula, pendientes, excluidos y envío) y verifica que el contenido es un PDF válido y no vacío.

## [0.20.0] - 2026-12-01

### Added

- **feat(chequeras)**: planilla de pagos **filtrada por sede**: `GET /api/tesoreria/report/chequeras/planilla/pagos/facultad/{facultadId}/tipoChequera/{tipoChequeraId}/lectivo/{lectivoId}/geografica/{geograficaId}` descarga `pagos.xlsx` con los pagos de una sola sede (`geograficaId`). El endpoint previo sin sede sigue respondiendo la planilla completa —consulta la sede `0`, que el core interpreta como todas— y conserva el archivo intermedio `pagos.{facultadId}.{tipoChequeraId}.{lectivoId}.xlsx`; la variante con sede agrega el sufijo `.{geograficaId}` a ese archivo.
- Nuevo puerto `ChequeraPagoPlanillaRepository`, modelo de dominio `ChequeraPagoPlanilla`, DTO `ChequeraPagoPlanillaDto`, adaptador `FeignChequeraPagoPlanillaRepositoryAdapter` y método `findPlanilla` en `ChequeraPagoClient` (`GET /api/tesoreria/core/chequeraPago/planilla/facultad/{facultadId}/tipoChequera/{tipoChequeraId}/lectivo/{lectivoId}/geografica/{geograficaId}`). El core entrega la fila ya resuelta (facultad, lectivo, tipo de chequera, sede, persona, mes, año, fecha, importe, tipo de pago y emails), sin transferir el grafo anidado de chequera/cuota/serie/persona/domicilio.
- Test `GeneratePlanillaPagosUseCaseImplTest`: verifica las columnas de la planilla plana con la sede pedida y que la variante sin sede consulte la sede `0`.

### Changed

- `GeneratePlanillaPagosUseCase` y `ChequerasReportService.generatePlanillaPagos` agregan la sobrecarga con `geograficaId`; la versión de tres argumentos delega en ella con `null`.
- La planilla de pagos escribe los textos nulos como celdas vacías y reemplaza persona, mes, año, fecha e importe nulos por `0` o vacío, para que un dato faltante del core no rompa la generación ni escriba celdas inválidas.

## [0.19.0] - 2026-11-24

### Added

- **feat(chequeras)**: planillas de **borradores abiertos** por facultad y sede, con layout propio (sin columnas de pagos): horizontal con una fila por borrador —estado, importe original, importe borrador, vencimiento y totales— y vertical con una fila por cuota, tres vencimientos y flags `pagado`/`baja`/`compensada`/`bloqueada`. Nuevos `GeneratePlanillaBorradorUseCase` y `GeneratePlanillaBorradorVerticalUseCase`, `BorradorRepository` con `BorradorClient` (`/api/tesoreria/core/emision/chequera/borradores`) y endpoints `GET /chequeras/planilla/detalle/borradores/...` (horizontal y vertical).
- `GET /api/tesoreria/report/chequeras/planilla/detalle/borradores/facultad/{facultadId}/lectivo/{lectivoId}/geografica/{geograficaId}` y `GET /api/tesoreria/report/chequeras/planilla/detalle/borradores/vertical/facultad/{facultadId}/lectivo/{lectivoId}/geografica/{geograficaId}`: descargan `detalle-borradores.xlsx` con los borradores abiertos de la sede. La planilla horizontal arma una fila por borrador (y por cuota cuando un período tiene más de un producto) con estado, DU, apellido y nombre, facultad, sede, carrera, curso, tipo de chequera, tipo de arancel, HPUM, beca y alternativa, más una columna por período con producto, importe original, importe borrador y vencimiento, y los totales original/borrador. La vertical arma una fila por cuota con las mismas columnas fijas, producto, cuota, año, mes, importe original, importe borrador, tres vencimientos y los flags pagado, baja, compensada y bloqueada. Los datos salen del core tal como los expone; el report no calcula ni reordena importes.
- **feat(chequeras)**: `POST /chequeras/planilla/detalle/zip` acepta `origen` (`CHEQUERAS` por defecto, `BORRADORES`), usa los generadores correspondientes y devuelve `detalle-borradores-{lectivoId}-{formato}.zip` con entradas `detalle-borradores-{facultadId}-{lectivoId}-{geograficaId}.xlsx`. Los XLSX se escriben en temporales únicos y se borran al comprimir.
- Modelo de dominio `Borrador`, `BorradorCuota`, `BorradorAlternativa`, `BorradorArancelTipo` y `OrigenPlanilla`, con su mapeo desde `BorradorDto` en `ChequerasMapper` y el adaptador `FeignBorradorRepositoryAdapter`.
- Tests: `GeneratePlanillaBorradorUseCaseImplTest` (una fila por borrador con importes original/borrador), `GeneratePlanillaBorradorVerticalUseCaseImplTest` (una fila por cuota con importes, vencimientos y flags), y casos nuevos en `GeneratePlanillaDetalleZipUseCaseImplTest` y `ChequerasReportControllerZipTest` (origen `BORRADORES`, nombre del ZIP y del archivo).

### Changed

- `GeneratePlanillaDetalleZipUseCase` y `ChequerasReportService.generatePlanillaDetalleZip` reciben `OrigenPlanilla`; `PlanillaDetalleZipRequest` incorpora `origen` como campo opcional, por lo que las solicitudes existentes siguen respondiendo `detalle-cuotas-{lectivoId}-{formato}.zip` sin cambios.

## [0.18.0] - 2026-11-13

### Added

- **PDF de facturas y notas de crédito de compras** («Ingreso de Comprobante de Compras» del sistema anterior): `GET /api/tesoreria/report/contable/comprobante/{proveedorMovimientoId}/pdf` ahora imprime también facturas y notas de crédito, además de las órdenes de pago. A4 vertical con logo, tipo y número, fecha, proveedor, CUIT, total, concepto, detalle de artículos (Detalle / Cantidad / Precio / Subtotal), asiento contable (Cuenta / Debe / Haber con totales) y leyenda «ANULADO el dd/MM/yyyy» si corresponde. Los importes salen tal como los guarda el core, con su signo (la nota de crédito en negativo), en formato es-AR.
- `GenerateComprobantePdfUseCase`: consulta el `tipo` en el core (`/detalle`) y elige el formato de orden de pago o el de compras. Nuevos `GenerateCompraPdfUseCase`, `CompraRepository`, `CompraPdfGenerator` (`OpenPdfCompraPdfGenerator`), `ComprobanteTipoRepository`, `CompraClient` (`/impresion-compra` y `/detalle`) y `FeignCompraRepositoryAdapter`.
- Tests del generador, del despacho, del adaptador y del caso de uso de compras.
### Changed

- `ComprobanteReportController` usa `GenerateComprobantePdfUseCase` y el archivo se llama `comprobante-{id}.pdf` (antes `orden-pago-{id}.pdf`). El `409 COMPROBANTE_NO_SOPORTADO` queda para lo que el core rechace y su mensaje pasa a «El comprobante no se puede imprimir».

## [0.17.0] - 2026-11-12

### Added

- `GET /api/tesoreria/report/contable/comprobante/{proveedorMovimientoId}/pdf`: reimpresión de la **orden de pago** en `orden-pago-{id}.pdf` (A4 vertical, `application/pdf`). Pide la orden al core (`GET /api/tesoreria/core/proveedorMovimiento/{id}/impresion`) y arma el PDF con OpenPDF: logo de la UM, «Nº: prefijo - número» sin ceros, fecha `dd/MM/yyyy`, proveedor (señor/es, CUIT, domicilio) y concepto, comprobantes que cancela con su total, valores con su total, traza contable compacta (cuenta, debe y haber con totales), total a pagar destacado y firmas de Secretaría y Rector. Los importes y totales son los que informa el core, con formato es-AR; las tablas repiten el encabezado si continúan en otra hoja y las páginas van numeradas. Una orden anulada lo indica con su fecha.
- Errores: `404 COMPROBANTE_INEXISTENTE` si el comprobante no existe, `409 COMPROBANTE_NO_SOPORTADO` si no es una orden de pago (las facturas y notas de crédito llegan después) y `502 CORE_NO_DISPONIBLE` si el core falla o no responde, con cuerpo `{status, error, codigo, message}`. Si el core no tiene aún el endpoint de impresión, el `404` se informa como `COMPROBANTE_INEXISTENTE`.
- Hexagonal (slice `contable`): modelo `OrdenPago`, puertos `GenerateOrdenPagoPdfUseCase`, `OrdenPagoRepository` y `OrdenPagoPdfGenerator`, caso de uso `GenerateOrdenPagoPdfUseCaseImpl`, cliente Feign `OrdenPagoClient` con `OrdenPagoImpresionDto` y `FeignOrdenPagoRepositoryAdapter`, generador `OpenPdfOrdenPagoPdfGenerator`, `ComprobanteReportController` y `ComprobanteReportExceptionAdvice`.
- Tests: `OpenPdfOrdenPagoPdfGeneratorTest`, `GenerateOrdenPagoPdfUseCaseImplTest`, `FeignOrdenPagoRepositoryAdapterTest` y `ComprobanteReportExceptionAdviceTest`.

## [0.16.0] - 2026-11-10

### Added

- `POST /api/tesoreria/report/contable/mayor/pdf`: exporta el mismo mayor a `mayor.pdf` (A4 apaisado, `application/pdf`). Recibe el mismo cuerpo que el Excel y el core (`desde`, `hasta` y `cuentas`, o `cuentaDesde`–`cuentaHasta`). Muestra el rango pedido arriba y, por cada cuenta, un bloque con saldo inicial, movimientos (con fecha, asiento, ejercicio, comprobante, proveedor, concepto, orden de pago, beneficiario, debe, haber, saldo y valor), totales y saldo final, con encabezado repetido en cada hoja y «Página n» al pie. Importes con formato es-AR, tal como los informa el core; el report no calcula ni reordena.
- Los rechazos del core (`409`, `404`) y el `502 CORE_NO_DISPONIBLE` se responden igual que en el Excel, sin generar archivo.
- Hexagonal (slice `contable`): puerto de salida `MayorPdfGenerator`, caso de uso `GenerateMayorPdfUseCase`/`Impl`, adaptador `OpenPdfMayorPdfGenerator` (OpenPDF, ya usado en chequeras) y el método `pdf` de `MayorReportController`.
- Tests: `GenerateMayorPdfUseCaseImplTest` y `OpenPdfMayorPdfGeneratorTest`.

## [0.16.0] - 2026-11-09

### Added
- **feat:** Nuevo endpoint `POST /api/tesoreria/report/chequeras/planilla/detalle/zip` que genera un ZIP (`detalle-cuotas-{lectivoId}-{formato}.zip`, `application/zip`) con una planilla de detalle `.xlsx` por cada facultad y sede solicitadas. Cada entrada se llama `detalle-cuotas-{facultadId}-{lectivoId}-{geograficaId}.xlsx` y se arma con el generador existente según el formato pedido: `HORIZONTAL` (`GeneratePlanillaDetalleUseCase`) o `VERTICAL` (`GeneratePlanillaDetalleVerticalUseCase`).
- Nuevo body `PlanillaDetalleZipRequest` (`lectivoId`, `formato` y `destinos` con `facultadId`/`geograficaId`): exige al menos un destino, admite como máximo 50 y deduplica los destinos repetidos. Una selección inválida o incompleta responde `400 Bad Request` sin generar archivos.
- Nuevos `GeneratePlanillaDetalleZipUseCase`, `DestinoPlanilla` y `FormatoPlanilla` en el slice hexagonal de chequeras, y el método correspondiente en `ChequerasReportService`.
- `Tool.generateFile` y `Tool.generateTemporaryFile` ahora aceptan un `MediaType` explícito (con sobrecargas que conservan `application/octet-stream` por defecto), de modo que el ZIP se descarga con su content type correcto.
- Se eliminan los XLSX temporales después de copiarlos al ZIP y el ZIP temporal se borra al cerrarse el stream de descarga o si la generación falla.
- Tests `GeneratePlanillaDetalleZipUseCaseImplTest` (formato, deduplicación, límite de 50, limpieza de temporales) y `ChequerasReportControllerZipTest` (ruta, body, nombre de descarga, content type y `400` por validación).

### Changed
- **chore:** Actualización de versión a `0.16.0`.

## [0.15.0] - 2026-11-03

### Added
- **feat:** Nuevo endpoint `GET /api/tesoreria/report/contable/plan-cuentas/excel` que devuelve un `.xlsx` (`plan-de-cuentas.xlsx`) con todo el plan de cuentas del core ordenado por número: número de cuenta (como texto, para que Excel no lo pase a notación científica), nombre, sede, grado, integradora y visible. La primera fila queda fija y con filtro, para filtrar por sede o grado en Excel.
- Nuevos `GeneratePlanCuentasExcelUseCase`, puerto `PlanCuentasRepository`, clientes Feign `CuentaClient` y `SedeClient` (`GET /cuenta/` y `GET /geografica/` del core, este último para resolver el nombre de la sede) y adaptador, todo en el slice `hexagonal/contable`.
- Tests de `GeneratePlanCuentasExcelUseCaseImpl` (columnas, orden, sede, Sí/No, fila fija con filtro) y de `FeignPlanCuentasRepositoryAdapter`.
> El Excel no calcula ni valida nada del plan: presenta lo que informa el core. Trae siempre el plan completo; no recibe filtros.

## [0.15.0] - 2026-11-02

### Added
- PDF independiente “Materias inscriptas” en `GET /api/tesoreria/report/chequeras/materias/facultad/{facultadId}/tipoChequera/{tipoChequeraId}/chequeraSerie/{chequeraSerieId}/alternativa/{alternativaId}`. Usa el encabezado del estado de chequera y la lista del endpoint separado `materiasInscriptas` del core.
- Un bloque por fuente recibida, con leyendas para fuentes no disponibles o sin inscripción. Tablas por curso y período, con columnas repetidas al continuar en otra página.
- Compatibilidad con fuentes, estados y períodos desconocidos. Pruebas con la fixture pública de 13 materias y prueba HTTP con core simulado, separada del E2E.

### Changed
- Versión `0.15.0`: funcionalidad aditiva posterior a `0.14.0`, ya registrada en este changelog. Se sincronizan Maven y README, que aún indicaban `0.13.3`.

## [0.14.0] - 2026-10-29

### Added
- **feat:** Nuevo endpoint `GET /api/tesoreria/report/recibos/facultad/{facultadId}/lectivo/{lectivoId}/persona/{personaId}/documento/{documentoId}` que lista los recibos de pago emitidos (con CAE) de una persona en una facultad y un lectivo, del más reciente al más antiguo. Cada recibo incluye `anho`, `mes`, `productoId` y `producto` (nombre, por ejemplo arancel o matrícula; salen del pago de la chequera en el core) y `pdfUrl` (`/api/tesoreria/sender/recibo/pdf/{facturacionElectronicaId}`), que se descarga desde `tesoreria-sender-service`.
- Nuevo slice `hexagonal/recibos` con caso de uso `ListRecibosUseCase`, puerto `RecibosRepository`, adaptador Feign y cliente `FacturacionElectronicaClient` hacia el core.
- `ChequeraPagoClient.findAllByChequera` (`chequeraPago/chequera/...` del core).
- `ChequeraSerieClient.findAllByPersonaLectivo` (`chequeraSerie/personaLectivo/...` del core).
- Tests del caso de uso (filtro por facultad, unión de chequeras, orden, recibos sin CAE, vacío y propagación de errores del core).
### Changed
- **chore:** Actualización de versión a `0.14.0`.

## [0.13.3] - 2026-10-23

### Changed
- **chore:** Actualización de Spring Boot de 4.1.1 a 4.1.2 (`spring-boot-starter-parent`)
- **chore:** Actualización de Spring Cloud de 2025.1.3 a 2025.1.4 (`spring-cloud.version`)
- **chore:** Actualización de SpringDoc OpenAPI de 3.0.3 a 3.1.1 (`springdoc-openapi-starter-webmvc-ui`)
- **chore:** Actualización de Apache POI de 5.5.1 a 6.0.0 (`poi` y `poi-ooxml`); los generadores Excel siguen usando la API `Workbook`/`XSSFWorkbook`, `Sheet`, `Row`, `Cell` y `CellStyle`
- **chore:** Actualización de ModelMapper de 3.2.6 a 3.2.8
- **chore:** Actualización de `commons-lang3` de 3.20.0 a 3.21.0 (`dependencyManagement`)
- **chore:** Actualización de JaCoCo de 0.8.13 a 0.8.15 (`jacoco-maven-plugin`)
- **chore:** El descubrimiento en Consul usa `query-passing: true`, de modo que Feign/LoadBalancer solo resuelve instancias con los checks en `passing`
- **chore:** Actualización de versión a `0.13.3`.

## [0.13.2] - 2026-10-22

### Removed
- Dependencia `spring-boot-starter-mail` y configuración `spring.mail`/`app.mail`: el servicio nunca envió correos (no tenía ningún `JavaMailSender`). El envío queda centralizado en `tesoreria-sender`.
- Variables `APP_MAIL_USERNAME`/`APP_MAIL_PASSWORD` del compose de tesorería.
- Configuración `management.health.mail.enabled: false` de `bootstrap.yml`, que ya no aplica al no existir el starter de correo.

### Changed
- **chore:** Actualización de versión a `0.13.2`.

### Fixed
- **fix:** `TipoChequeraDto` ahora anota con `@Builder.Default` los campos con valor inicial (`nombre`, `prefijo`, `geograficaId`, `claseChequeraId`, `imprimir`, `contado`, `multiple`), de modo que `TipoChequeraDto.builder()` respeta esos valores por defecto en lugar de asignar `null`/`0`.

## [0.13.1] - 2026-10-22

### Changed
- **chore:** Actualización de Spring Boot de 4.1.0 a 4.1.1
- **chore:** Actualización de Spring Cloud de 2025.1.2 a 2025.1.3 (`spring-cloud.version`)
- **chore:** El registro en Consul ahora usa `health-check-path: /actuator/health/readiness` con `health-check-critical-timeout: 5m`, de modo que un servicio en estado crítico se poda del catálogo tras cinco minutos
- **chore:** Actualización de versión a `0.13.1`

## [0.13.0] - 2026-10-19

### Added
- **feat:** El PDF "Estado de Chequera" muestra todos los tipos de débito automático de la chequera
  - Nuevo campo `tipoDebito` en `DebitoEstado` y `DebitoEstadoDto`, mapeado en `ChequerasMapper`
  - `OpenPdfEstadoChequeraPdfGenerator` agrupa los débitos en una tabla por tipo (orden alfabético con `TreeMap`), con un título por grupo y el valor `Sin tipo` cuando el dato no viene informado
  - `EstadoChequeraFixture` mezcla "Débito Directo" y "Débito VISA" para cubrir ambos tipos
  - Nueva prueba `GenerateEstadoChequeraUseCaseImplTest`: valida el nombre del archivo, que el PDF tenga dos hojas y que se elimine el archivo parcial cuando falla el generador

### Changed
- **refactor:** Se quitó el path variable `debitoTipoId` del endpoint de estado de chequera: `GET /api/tesoreria/report/chequeras/estado/facultad/{facultadId}/tipoChequera/{tipoChequeraId}/chequeraSerie/{chequeraSerieId}/alternativa/{alternativaId}`. El cliente Feign ahora consume `GET /api/tesoreria/core/chequera/estado/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/{alternativaId}` (cambio incompatible con la firma anterior)
- **refactor:** El nombre del archivo generado pasa a `estado-chequera.{facultadId}.{tipoChequeraId}.{chequeraSerieId}.{alternativaId}.pdf`
- **ci:** `deploy-staging.yml` despliega en paralelo a los entornos `staging` y `staging-new` mediante una matriz con `fail-fast: false`
- **docs:** Diagrama `generacion-reporte.mmd` actualizado con el endpoint sin `debitoTipoId`
- **chore:** Actualización de versión a `0.13.0`

### Fixed
- **fix:** La insignia "HPUM" solo se dibuja cuando la chequera es HPUM; se eliminó el recuadro "NO HPUM"

## [0.12.0] - 2026-09-30

### Added
- **feat:** Reporte "Estado de Chequera" en PDF dentro del módulo hexagonal de chequeras
  - Nuevos modelos de dominio de lectura: `EstadoChequera`, `ProductoEstado`, `CuotaEstado`, `DebitoEstado` (titular, cuotas agrupadas por producto con subtotales, adhesión al débito automático e indicador HPUM)
  - Nuevo puerto de entrada: `GenerateEstadoChequeraUseCase` con su implementación `GenerateEstadoChequeraUseCaseImpl`, que elimina el archivo si el PDF falla a mitad de generación
  - Nuevos puertos de salida: `EstadoChequeraPdfGenerator` y el método `findEstadoChequera()` en `ChequeraRepository`
  - Nuevo adaptador `OpenPdfEstadoChequeraPdfGenerator`: PDF A4 de dos hojas — hoja 1 con grilla de tarjetas del encabezado, insignia HPUM, código de chequera y bloques de cuotas por producto con subtotales; hoja 2 con la adhesión al débito automático; logos UM/ETEC cargados desde el classpath (facultad 15 usa la marca ETEC)
  - Nuevo endpoint: `GET /api/tesoreria/report/chequeras/estado/facultad/{facultadId}/tipoChequera/{tipoChequeraId}/chequeraSerie/{chequeraSerieId}/alternativa/{alternativaId}/debitoTipo/{debitoTipoId}` (descarga `estado-chequera.pdf`)
  - Nuevos DTOs (`EstadoChequeraDto`, `ProductoEstadoDto`, `CuotaEstadoDto`, `DebitoEstadoDto`), mapeo en `ChequerasMapper` y método `findEstadoChequera()` en `ChequeraClient`, que consume `GET /api/tesoreria/core/chequera/estado/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/{alternativaId}/{debitoTipoId}` ya armado por core-service
  - Nuevos recursos: imágenes institucionales `src/main/resources/images/marca_um.png` y `src/main/resources/images/marca_etec.png`
  - Nuevas pruebas: `EstadoChequeraFixture`, `OpenPdfEstadoChequeraPdfGeneratorTest` y `FeignChequeraRepositoryAdapterEstadoChequeraTest`
  - Nueva dependencia: `com.github.librepdf:openpdf:3.0.5`

### Changed
- **docs:** Diagramas Mermaid actualizados (`arquitectura-general.mmd` y `generacion-reporte.mmd`) para incluir el flujo del PDF de estado de chequera y los nuevos modelos de dominio (22 entidades en chequeras)
- **chore:** Actualización de versión a `0.12.0`

## [0.11.1] - 2026-09-22

### Added
- **chore:** Nuevos pipelines de despliegue en GitHub Actions para los entornos develop y staging
  - `deploy-develop.yml`: verifica la aplicación con `mvn -B verify` (JDK 25, Temurin) en PRs y pushes a `develop`; en push construye y publica la imagen Docker etiquetada con `${{ github.sha }}` (Buildx + caché GHA) y despliega desde un runner self-hosted ejecutando `deploy-tesoreria-report-develop.sh`
  - `deploy-staging.yml`: mismo flujo de verificación, build/publish y despliegue para la rama `staging`, ejecutando `deploy-tesoreria-report-staging.sh`
  - Ambos workflows usan `concurrency` propia, `permissions: contents: read` y environments `develop`/`staging`

## [0.11.0] - 2026-07-03

### Added
- **feat:** Nuevo módulo contable con arquitectura hexagonal para generar planilla de "Lectivo Total Imputación"
  - Nuevos modelos de dominio: `Cuenta`, `LectivoTotalImputacion`
  - Nuevo puerto de entrada: `GenerateLectivoTotalImputacionReportUseCase`
  - Nuevo puerto de salida: `LectivoTotalImputacionRepository`
  - Nueva capa `application` con servicio fachada (`ContableReportService`) e implementación de caso de uso
  - Nueva capa `infrastructure` con cliente Feign, adaptador, DTOs (`CuentaDto`, `LectivoTotalImputacionDto`), mapper (`ContableMapper`) y controlador REST
  - Nuevo endpoint: `GET /api/tesoreria/report/contable/planilla/lectivo/{lectivoId}`
  - Reporte Excel generado con columnas: Facultad, Tipo Chequera, Geográfica, Producto, Cuenta Contable, Nombre Cuenta

### Changed
- **chore:** Ampliado escaneo de `@EnableFeignClients` en `ReportConfiguration` para incluir todos los paquetes hexagonales (`um.tesoreria.report.hexagonal`)

## [0.10.1] - 2026-07-02

### Changed
- **chore:** Añadido log de depuración en `GeneratePlanillaDetalleVerticalUseCaseImpl` para trazabilidad en lectura de pagos

## [0.10.0] - 2026-06-27

### Added
- **feat:** Nueva planilla de detalle vertical (`generatePlanillaDetalleVertical`)
  - Nuevo `GeneratePlanillaDetalleVerticalUseCase` y su implementación para generar planillas Excel con diseño vertical
  - Nuevo endpoint `GET /planilla/detalle/vertical/facultad/{facultadId}/lectivo/{lectivoId}/geografica/{geograficaId}`
  - Incluye las mismas columnas que la planilla de detalle horizontal: Chequera, DU, Apellido/Nombre, Facultad, Sede, Carrera, Curso, Tipo Chequera, Tipo Arancel, HPUM, Beca, Alternativa, Producto, Cuota, Año, Mes, Importe, Vencimiento, Pago, Medio, Pagado, id MP
  - Optimización de E/S paralela con Virtual Threads y Semaphore (límite 20 concurrencia)
- **feat:** Método `jsonify()` añadido a `ChequeraCuotaPagos` para serialización JSON en debugging

### Changed
- **refactor:** `ChequerasReportService` actualizado para delegar en `GeneratePlanillaDetalleVerticalUseCase`
- **chore:** Banner de aplicación limpiado y simplificado
- **chore:** Actualización de versión a `0.10.0`

## [0.9.0] - 2026-06-27

### Added
- **feat:** Migración a arquitectura hexagonal para el módulo de chequeras
  - Nueva capa `domain` con modelo (`ArancelTipo`, `Carrera`, `ChequeraCuota`, `ChequeraCuotaPagos`, `ChequeraPago`, `ChequeraSerie`, `ClaseChequera`, `CuotaPeriodo`, `Domicilio`, `Facultad`, `Geografica`, `Lectivo`, `Legajo`, `Persona`, `Plan`, `Producto`, `TipoChequera`, `TipoPago`)
  - Nuevos puertos de dominio: 2 interfaces de use case (`GeneratePlanillaDetalleUseCase`, `GeneratePlanillaPagosUseCase`) y 7 repositorios
  - Nueva capa `application` con servicio fachada (`ChequerasReportService`) e implementaciones de use cases
  - Nueva capa `infrastructure` con 7 adaptadores Feign, mapper (`ChequerasMapper`) y controlador REST

### Changed
- **refactor:** Migración de `ChequerasController` → `ChequerasReportController` en paquete hexagonal
- **refactor:** Migración de `ChequerasService` → `ChequerasReportService` + use cases desacoplados
- **refactor:** Migración de todos los DTOs a `hexagonal.chequeras.infrastructure.client.dto`
- **refactor:** Migración de todos los clientes Feign a `hexagonal.chequeras.infrastructure.client`
- **refactor:** ReportConfiguration actualizado para escanear nuevo paquete de clients
- **refactor:** PingController simplificado usando `@RequiredArgsConstructor` de Lombok
- **refactor:** Eliminación de exlusión log4j2 de spring-boot-starter
- **chore:** Actualización de SpringDoc OpenAPI de 3.0.2 a 3.0.3
- **chore:** Eliminación de versión explícita de Lombok en annotation processor paths

## [0.8.1] - 2026-06-27

### Fixed
- **fix:** Corregido formato de zona horaria en serialización JSON de fechas (`Z` → `XX`) en 8 DTOs (`ChequeraCuotaDto`, `ChequeraSerieDto`, `DomicilioDto`, `LectivoDto`, `ChequeraCuotaPagosDto`, `ChequeraPagoDto`, `LegajoDto`, `PlanDto`) para compatibilidad con ISO 8601

### Changed
- **perf:** Optimización de E/S paralela en `ChequerasService.generatePlanillaDetalle()` usando Virtual Threads con Semaphore (límite 20 concurrencia) para mejorar rendimiento en consultas a core-service
- **perf:** Cache de `CellStyle` de fechas para evitar creación redundante por cada celda en ambas planillas
- **perf:** `autoSizeColumn` limitado a las primeras 10 columnas; ancho fijo (~15-16 caracteres) para columnas repetitivas de períodos
- **chore:** Actualización de Spring Boot de 4.0.7 a 4.1.0
- **chore:** Actualización de Spring Cloud de 2025.1.0 a 2025.1.2
- **refactor:** Logs condicionales con `isDebugEnabled()` y uso de `log.error` en lugar de `log.debug` para errores de escritura

## [0.8.0] - 2026-06-11

### Added
- **feat:** Agregadas columnas "HPUM" y "Beca" en la planilla de detalle de chequeras (`generatePlanillaDetalle`)
  - Nueva columna "HPUM": marca con "X" si la chequera tiene habilitado HPUM (campo `hpum` en `ChequeraSerieDto`)
  - Nueva columna "Beca": muestra el porcentaje de beca asociado (`becaPorcentaje` en `ChequeraSerieDto`)
  - Nuevos campos en DTO: `becaResolucion`, `becaFecha`, `becaUserId` para soporte completo de datos de beca
- **chore:** Nueva dependencia `commons-fileupload:1.6.0` para manejo de subida de archivos

### Changed
- **refactor:** Extracción del método `jsonify()` en `ChequeraSerieDto` a la utilidad `Jsonifier.builder(this).build()`
- **chore:** Actualización de Spring Boot de 4.0.5 a 4.0.7
- **chore:** Actualización de GitHub Actions:
  - `actions/checkout@v4` → `v6`
  - `actions/setup-java@v4` → `v5`
  - `actions/cache@v4` → `v5`
  - `actions/upload-pages-artifact@v3` → `v4`
  - `actions/deploy-pages@v4` → `v5`
  - `docker/login-action@v3` → `v4`
  - `docker/metadata-action@v5` → `v6`
  - `docker/setup-buildx-action@v3` → `v4`
  - `docker/build-push-action@v6` → `v7`

### Docs
- **docs:** Actualización de diagramas Mermaid para reflejar nuevas columnas HPUM y Beca
- **docs:** Corrección en pipeline de documentación para incluir diagramas Mermaid en la página generada

## [0.7.0] - 2026-03-22

### Added
- **feat:** Agregada columna "id MP" (ID de Mercado Pago) en la planilla de detalle de chequeras (`generatePlanillaDetalle`)
  - Nueva columna muestra el identificador de Mercado Pago para cada pago
  - Los datos se obtienen del campo `idMercadoPago` en `ChequeraPagoDto`

### Changed
- **refactor:** Uso de `@RequiredArgsConstructor` de Lombok en `ChequerasController` y `ChequerasService`
- **refactor:** Eliminación de constructores explícitos, utilizando generación automática de Lombok

## [0.6.0] - 2026-02-16

### Added
- **feat:** Agregadas columnas de email en la planilla de pagos (`generatePlanillaPagos`)
  - Nueva columna: "e-mail Institucional" - extrae el email institucional del domicilio asociado a la chequera
  - Nueva columna: "e-mail Personal" - extrae el email personal del domicilio asociado a la chequera
  - Los datos se obtienen a través de la relación `chequeraPago.chequeraCuota.chequeraSerie.domicilio`

## [0.5.0] - 2026-02-03
### Changed
- **chore:** Actualización de Spring Boot de 3.5.8 a 4.0.2
- **chore:** Actualización de Java de 24 a 25
- **chore:** Actualización de Spring Cloud de 2025.0.0 a 2025.1.0
- **chore:** Actualización de SpringDoc OpenAPI de 2.8.10 a 3.0.1
- **chore:** Actualización de Apache POI de 5.4.1 a 5.5.1
- **chore:** Actualización de ModelMapper de 3.2.4 a 3.2.6
- **chore:** Actualización de Apache Commons Lang3 de 3.18.0 a 3.20.0
- **chore:** Actualización de GitHub Actions workflow para usar JDK 25
- **chore:** Actualización de Dockerfile para usar JDK/JRE 25

### Removed
- **chore:** Eliminación de configuración executable del Spring Boot Maven Plugin

## [0.4.1] - 2025-10-22
### Changed
- **chore:** Actualización de Spring Boot de 3.5.5 a 3.5.6.

### Fixed
- **fix:** Mejora en la lógica de generación de reportes en `ChequerasService` para manejar cuotas dadas de baja, mostrando "Baja" en lugar del importe cuando corresponde.

## [0.4.0] - 2025-09-07
### Added
- **feat:** Nuevo endpoint REST para generación de planilla de detalle por sede (`/planilla/detalle/facultad/{facultadId}/lectivo/{lectivoId}/geografica/{geograficaId}`).
- **feat:** Cliente Feign `GeograficaClient` y DTOs asociados (`GeograficaDto`, `FacultadDto`, etc.).
- **feat:** Nuevos DTOs para soporte de reportes avanzados (`ClaseChequeraDto`, `DomicilioDto`, `LectivoDto`, `PersonaDto`, `TipoChequeraDto`, y core DTOs).
- **feat:** Utilidad `Tool` para generación de archivos y mejoras en utilidades de serialización JSON (`Jsonifier`).

### Changed
- **refactor:** Lógica de generación de reportes en `ChequerasService` ahora soporta sede (`geograficaId`) y maneja mejor los datos nulos.
- **refactor:** Mejoras en logging y trazabilidad de generación de reportes.
- **chore:** Configuración avanzada de timeouts para Feign en `bootstrap.yml`.

### Fixed
- **fix:** Validaciones adicionales para evitar errores con datos nulos en reportes.

### Docs
- **docs:** Actualización de diagramas y documentación automática para reflejar nuevos endpoints y estructura de DTOs.

## [0.3.0] - 2025-09-05
### Added
- **feat:** Añadido método `jsonify()` y utilitario `Jsonifier` para serialización JSON en DTOs.
- **feat:** Nuevo endpoint de test en `ChequeraSerieClient` (`/lectivo/test/{facultadId}/{lectivoId}`).
- **feat:** Logging detallado de entidades y pagos en generación de reportes.

### Changed
- **refactor:** Simplificación y mejora de la lógica de generación de reportes en `ChequerasService` (uso de streams, agrupamiento y logging).
- **refactor:** Eliminación de dependencias y parámetros no utilizados en servicios y DTOs.
- **chore:** Actualización de dependencias:
  - Spring Boot: `3.5.4` → `3.5.5`
  - SpringDoc OpenAPI: `2.8.9` → `2.8.10`

### Fixed
- **fix:** Corrección de estilos y formato en generación de celdas de fechas en reportes Excel.

### Docs
- **docs:** Revisión de diagramas y documentación automática para reflejar la nueva estructura y utilidades.

## [0.2.0] - 2025-08-26
### Added
- **feat:** Se añade la funcionalidad para generar una planilla de pagos, incluyendo un nuevo endpoint y los clientes Feign necesarios (`ChequeraPagoClient`, `FacultadClient`, `TipoChequeraClient`).
### Changed
- **refactor:** Se estandariza la configuración de todos los clientes Feign para mejorar la legibilidad y prevenir conflictos.
- **chore:** Se actualiza la dependencia de Spring Boot a la versión `3.5.4`.
### Fixed
- **fix:** Se corrigen los permisos de usuario en el `Dockerfile` para el directorio de la aplicación.
- **fix:** Se soluciona un problema en la generación de reportes que mostraba períodos sin datos.
- **fix:** Se corrige la versión de SpringDoc OpenAPI y se añade una entrada faltante en el changelog.
### Docs
- **docs:** Se actualiza la documentación y las versiones de las dependencias en el `README.md`.
- **docs:** Se actualiza el branding y se eliminan diagramas obsoletos en la documentación automática.

---

## [0.1.0] - 2025-08-18
### Added
- **feat:** Se añade la funcionalidad para generar una planilla de pagos, incluyendo un nuevo endpoint y los clientes Feign necesarios (`ChequeraPagoClient`, `FacultadClient`, `TipoChequeraClient`).
### Changed
- **refactor:** Se estandariza la configuración de todos los clientes Feign para mejorar la legibilidad y prevenir conflictos.
- **chore:** Se actualiza la dependencia de Spring Boot a la versión `3.5.4`.
### Fixed
- **fix:** Se corrigen los permisos de usuario en el `Dockerfile` para el directorio de la aplicación.

---

## [00.1-SNAPSHOT] - 2025-05-31

### Changed
- Actualización de documentación y versiones de dependencias
  - Actualización de README.md con versiones actuales de dependencias
  - Eliminación de referencias a tecnologías no utilizadas (OpenPDF, ZXing)
  - Actualización de CHANGELOG.md para reflejar cambios recientes
  - Actualización de pom.xml con versiones verificadas de dependencias
  - Actualización de TipoChequeraDto.java

## [0.0.1-SNAPSHOT] - 2025-04-21

### Added
- Integración con Spring Boot 3.5.0
- Sistema de caché con Caffeine
- Integración con Eureka para registro de servicios
- Documentación con SpringDoc OpenAPI 2.8.9
- Configuración de correo electrónico
- Soporte para múltiples formatos de reportes
- Generación de reportes Excel con Apache POI 5.4.1
- Migración de DTOs a Java con Lombok

### Changed
- Refactorización de endpoints y manejo de planes en reportes de chequeras
  - Eliminación del parámetro geograficaId del endpoint /planilla/detalle
  - Actualización de ChequeraSerieClient para coincidir con cambios en endpoints
  - Mejora en el manejo de planes nulos en generación de reportes
  - Mejora en el formato de carrera para manejar planes nulos
- Migración de DTOs de Kotlin a Java
  - Migración completa de DTOs de Kotlin a Java
  - Adición de anotaciones Lombok para reducir código boilerplate
  - Adición de @JsonFormat para manejo adecuado de fechas
  - Actualización de la configuración de logging
  - Eliminación de dependencia de Kotlin

### Removed
- Eliminación de archivos DTOs en Kotlin
- Eliminación de dependencia de Kotlin
- Eliminación del parámetro geograficaId del endpoint /planilla/detalle

### Fixed
- Manejo de planes nulos en generación de reportes
- Formato de carrera para planes nulos

### Security
- N/A

## [0.0.1-SNAPSHOT] - 2025-03-29

### Added
- Estructura inicial del proyecto
- Configuración básica de Spring Boot
- Configuración de Maven
- Configuración de Docker
- Configuración de GitHub Actions
- Documentación inicial
- Configuración de Jekyll para la documentación