# Users CLI con DDD y arquitectura hexagonal

Ejemplo pedagógico simple para comprender las bases de Domain-Driven Design (DDD) y arquitectura hexagonal en Java, sin depender de frameworks avanzados ni contenedores de inyección de dependencias.

## Objetivo

El proyecto muestra cómo estructurar y organizar el código separando las reglas de negocio, los casos de uso, los puertos y los adaptadores.

La intención no es construir una aplicación lista para producción. El objetivo es facilitar el aprendizaje de los conceptos fundamentales antes de incorporar herramientas como Spring, bases de datos, proveedores de caché, ORM o mecanismos automáticos de inyección de dependencias.

## Casos de uso

La aplicación permite gestionar usuarios desde una interfaz de línea de comandos:

1. Registrar un usuario.
2. Buscar un usuario por ID.
3. Listar los usuarios registrados.

Los datos se almacenan en memoria durante la ejecución de la aplicación.

## Arquitectura

El proyecto aplica arquitectura hexagonal para mantener las reglas de negocio independientes de la interfaz de usuario y del mecanismo de persistencia.

```text
src/main/java/com/jcaa/udec/collections
├── domain
│   ├── core
│   │   ├── exception
│   │   ├── model
│   │   └── valueobject
│   └── port
│       └── out
├── application
│   └── service
├── adapter
│   └── persistence
│       └── memory
└── entrypoint
    ├── cli
    └── controller
```

### Dominio

Contiene el modelo `Usuario`, las excepciones y los Value Objects responsables de proteger las invariantes:

- `UsuarioId`
- `NombreUsuario`
- `Password`
- `Email`

### Aplicación

Contiene los servicios que coordinan los casos de uso y se comunican con el exterior mediante puertos.

### Adaptadores

Implementan persistencia en memoria para guardar y consultar usuarios. No son mocks: son implementaciones concretas no durables.

### Entrypoints

Incluyen la interfaz CLI y el controlador que transforma las entradas del usuario en comandos de aplicación.

## Decisiones pedagógicas

- Las dependencias se ensamblan manualmente en `Main`.
- No se utiliza Spring ni un contenedor de inyección de dependencias.
- No se utiliza una base de datos.
- No se utiliza ORM.
- No se utiliza caché.
- La persistencia en memoria permite observar con claridad el flujo entre capas.

## Requisitos

- Java 17 o superior.
- Maven 3.9 o superior.

## Ejecutar pruebas

```bash
mvn clean install
```

## Revisar cobertura

El build genera el reporte JaCoCo en:

```text
target/site/jacoco/index.html
```

Para revisar la cobertura diferencial respecto a `main`:

```bash
diff-cover target/site/jacoco/jacoco.xml --compare-branch=main
```
Debes instalar **diff-cover** que es una utilidad desarrollando sobre Python.

## Ejecutar la aplicación

```bash
mvn org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.mainClass=com.jcaa.udec.Main
```

---

# Examen final - Unidad 4: consultas, reportes y notificaciones

CEA asignado: **emisoras de radio** (programas, emisiones y encuestas de audiencia). Esta unidad amplia la
aplicacion de consola con cinco consultas SQL (JDBC, sin ORM), una base de datos remota en **Aiven for
PostgreSQL**, la exportacion de resultados a JSON, Excel y PDF (patron Strategy) y una notificacion por
correo (SMTP). El menu, la arquitectura hexagonal y los casos de uso de `Usuario` y `Radio` se conservan.

## Como ejecutar

1. Crear las tablas y cargar los datos de prueba en la base (local o remota), en este orden:
   `database/01_ddl_cea_emisoras.sql` y `database/02_dml_datos_prueba.sql`.
2. Configurar las variables de entorno de la siguiente tabla (en IntelliJ: *Run > Edit Configurations >
   Environment variables*). **Las credenciales nunca se guardan en el repositorio.**
3. Ejecutar `com.jcaa.udec.Main` y elegir la opcion `10 - Reportes y notificaciones del CEA`.

| Variable | Para que sirve | Ejemplo |
|---|---|---|
| `CEA_DB_URL` | URL JDBC de la base | `jdbc:postgresql://<host>:<puerto>/defaultdb?sslmode=require` |
| `CEA_DB_USER` | Usuario de la base | `avnadmin` |
| `CEA_DB_PASSWORD` | Contrasena de la base | *(la entrega el proveedor)* |
| `CEA_SMTP_HOST` | Servidor SMTP | `smtp-relay.brevo.com` |
| `CEA_SMTP_PORT` | Puerto SMTP (por defecto 587) | `587` |
| `CEA_SMTP_USER` | Usuario SMTP | *(login SMTP de Brevo)* |
| `CEA_SMTP_PASSWORD` | Clave SMTP | *(clave SMTP de Brevo)* |
| `CEA_SMTP_FROM` | Correo remitente (verificado en el proveedor) | `reportes@midominio.test` |
| `CEA_REPORTE_DESTINATARIO` | Cuenta de prueba que recibe la notificacion | `docente@ejemplo.test` |
| `CEA_REPORTES_DIR` | Carpeta de salida de los reportes (por defecto `reportes`) | `reportes` |

Opcionales: `CEA_SMTP_FROM_NAME`, `CEA_SMTP_AUTH` y `CEA_SMTP_STARTTLS` (por defecto `true`).
Si no se define ninguna variable de base de datos, la aplicacion usa `localhost:5432/cea_emisoras` con el usuario
`postgres`.

## Consultas implementadas

Los numeros corresponden a la posicion del enunciado en el listado de consultas del CEA. Los valores que
ingresa el usuario se envian con `PreparedStatement` y se validan antes en el dominio.

| Menu | Enunciado original | Filtro | Resultado esperado con los datos de prueba |
|---|---|---|---|
| 1 | N.º 18: Enumere todos los programas producidos por una compania productora especifica | RFC de la productora | `PCA120315AB1` -> *Buenos Dias Cartagena*, *El Gol del Caribe* y *Resumen Deportivo* (3 registros) |
| 2 | N.º 22: Identifique todas las emisiones de programas realizadas por una radio especifica | ID de la radio | Radio `1` -> 5 emisiones, de *Noticias del Medio Dia* (2026-10-14) a *Ritmo Tropical* (2026-11-23) |
| 3 | N.º 47: Calcule el porcentaje de aprobacion para un genero de programa especifico (agregacion) | Genero | `musical` -> 3 encuestas, 320 encuestados, 240 aprobaciones, **75.00 %** |
| 4 | N.º 17: Determine el operador que ha participado en mas programas (agregacion) | Ninguno | *Julian Castro* con **3** programas |
| 5 | N.º 9 y N.º 36: Liste los conductores que han trabajado en programas musicales / deportivos, generalizado a cualquier genero (cruce de 3 tablas) | Genero | `periodistico` -> *Ana Martinez* (Buenos Dias Cartagena) y *Paola Rios* (Noticias del Medio Dia) |

Cada consulta se puede exportar a **JSON**, **Excel (.xlsx)** o **PDF**, y luego se ofrece enviar la notificacion por
correo con el nombre de la consulta, la fecha, el formato y la cantidad de registros (sin contrasenas ni datos
sensibles). Los archivos se guardan en la carpeta `reportes/`, que esta excluida del repositorio.

## Modelo de datos

- El diagrama entidad-relación (DER) y el modelo relacional se entregan mediante enlaces directos en el PDF de entrega del examen final.
- DDL (11 tablas con llaves, restricciones e indices): `database/01_ddl_cea_emisoras.sql`.
- DML (datos de prueba ficticios): `database/02_dml_datos_prueba.sql`.
- `database/cea_emisoras_backup.sql` es el script de la unidad 3 (solo la tabla `radio`); la tabla `radio` del DDL es la misma.

## Donde esta cada cosa (arquitectura hexagonal)

| Concepto | Ubicacion |
|---|---|
| Puertos de salida | `domain/port/out`: `ConsultasCeaPort`, `ExportadorResultadoPort`, `EmailSenderPort` |
| Casos de uso (puertos de entrada) | `application/service/ports/in`: `ConsultarCeaUseCase`, `ExportarReporteUseCase`, `NotificarReporteUseCase` |
| Servicios de aplicacion | `application/service`: `ConsultarCeaService`, `ExportarReporteService`, `NotificarReporteService` |
| Adaptador JDBC de las consultas | `adapter/persistence/postgres/ConsultasCeaPostgresAdapter` |
| Patron Strategy (contrato y estrategias) | Contrato `ExportadorResultadoPort`; estrategias `JsonExportador`, `ExcelExportador` y `PdfExportador` en `adapter/export`; contexto `ExportarReporteService` |
| Adaptador SMTP | `adapter/email/JavaMailEmailSenderAdapter` y `SmtpConfig` |
| Consola | `entrypoint/cli/ReportesCli` (menu) y `entrypoint/controller/ReporteControladorImpl` |

Flujo de una consulta: `ReportesCli` -> `ReporteControladorImpl` -> `ConsultarCeaService` (valida el filtro con los
Value Objects) -> `ConsultasCeaPort` -> `ConsultasCeaPostgresAdapter` (JDBC) -> `ResultadoConsulta`, que es el
contrato que reciben todos los exportadores.

## Fallos controlados

- **La base no responde:** se muestra `ERROR: No fue posible consultar la base de datos...` y se vuelve al menu
  (tiempos de espera de 10 s para conectar y 30 s para responder).
- **Falla el correo:** el archivo se conserva y la consola muestra por separado `Exportacion: OK` y
  `Notificacion: FALLO`, con la ruta del archivo. Desde el menu se puede reintentar la notificacion.
