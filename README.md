# Sistema Seguro de Inventario y Generación de Reportes

Aplicación web académica desarrollada con Spring Boot para administrar productos y categorías, proteger operaciones según roles y entregar el inventario en HTML, JSON, CSV, XLSX, XML y PDF.

## Objetivo académico

El proyecto integra los contenidos principales de Lenguaje de Programación II: MVC, JPA, relaciones entre tablas, validación, seguridad, manejo de excepciones, interoperabilidad, JasperReports, pruebas y Git.

## Tecnologías

- Java 17 y Maven Wrapper.
- Spring Boot 3.5.16.
- Spring MVC, Thymeleaf y Validation.
- Spring Data JPA y MySQL.
- Spring Security 6, roles y BCrypt.
- Apache POI 5.5.1 para XLSX.
- Jackson XML para XML.
- JasperReports 7.0.7 para PDF.
- Bootstrap 5.3.8 mediante CDN.
- JUnit 5, MockMvc y Spring Security Test.

## Arquitectura

```text
Navegador / cliente HTTP
        |
        v
Controller MVC / REST / Reportes
        |
        v
Service (reglas y exportaciones)
        |
        v
Repository (Spring Data JPA)
        |
        v
MySQL: categoria y producto
```

El código utiliza los paquetes `config`, `controller`, `entity`, `exception`, `interoperabilidad`, `repository` y `service` bajo `com.son.inventario`.

## Requisitos

- JDK 17.
- MySQL disponible en `localhost:3306`.
- Git.
- Conexión a Internet para cargar Bootstrap durante el uso de las vistas.

No es obligatorio instalar Maven porque el repositorio incluye Maven Wrapper.

## Preparación de MySQL

1. Abre MySQL Workbench.
2. Ejecuta [database/inventario_seguro.sql](database/inventario_seguro.sql).
3. Verifica que existan la base `inventario_seguro` y las tablas `categoria` y `producto`.

Para cargar 30 registros de demostración, ejecuta después
[database/datos_productos_demo.sql](database/datos_productos_demo.sql). El script agrega diez
productos por categoría y puede repetirse sin duplicarlos.

El procedimiento `SP_LISTAR_PRODUCTOS` se crea o actualiza automáticamente al iniciar la aplicación mediante `src/main/resources/db/procedures.sql`.

## Configuración segura

La contraseña de MySQL no está escrita en el repositorio. En PowerShell configura las variables antes de ejecutar:

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="tu_contraseña_local"
```

Consulta [application.properties.example](application.properties.example) para ver la configuración esperada.

## Ejecución

```powershell
.\mvnw.cmd spring-boot:run
```

Después abre `http://localhost:8080`. Spring Security enviará al formulario de acceso.

## Usuarios académicos de prueba

| Usuario | Contraseña de demostración | Rol | Permisos |
|---|---|---|---|
| `admin` | `Admin123!` | ADMIN | Consultar, registrar, editar, eliminar y exportar |
| `consulta` | `Consulta123!` | USER | Consultar, ver detalle y exportar |

Son credenciales locales de demostración, no credenciales personales. En el código solo se almacenan sus hashes BCrypt.

## Rutas principales

| Método | Ruta | Resultado | Acceso |
|---|---|---|---|
| GET | `/` | Inicio | ADMIN/USER |
| GET | `/productos` | Listado y búsqueda | ADMIN/USER |
| GET | `/productos/stock-bajo` | Consulta por límite de stock | ADMIN/USER |
| GET | `/productos/nuevo` | Formulario de registro | ADMIN |
| POST | `/productos/guardar` | Registra un producto | ADMIN |
| GET | `/productos/detalle/{id}` | Detalle | ADMIN/USER |
| GET | `/productos/editar/{id}` | Formulario de edición | ADMIN |
| POST | `/productos/actualizar/{id}` | Actualiza | ADMIN |
| POST | `/productos/eliminar/{id}` | Elimina | ADMIN |
| GET | `/api/productos` | JSON de productos | ADMIN/USER |
| GET | `/api/productos/{id}` | JSON individual | ADMIN/USER |
| GET | `/api/productos/procedimiento` | JSON usando `SP_LISTAR_PRODUCTOS` | ADMIN/USER |

## Interoperabilidad y reportes

| Ruta | Content-Type | Disposición | Aplicación habitual |
|---|---|---|---|
| `/reportes/productos/csv` | `text/csv` | `attachment` | Excel o editor de texto |
| `/reportes/productos/excel` | MIME de XLSX | `attachment` | Microsoft Excel o LibreOffice |
| `/reportes/productos/xml` | `application/xml` | `attachment` | Navegador o editor XML |
| `/reportes/productos/pdf` | `application/pdf` | `inline` | Visor PDF del navegador |

`attachment` solicita una descarga. `inline` permite mostrar el contenido en el navegador cuando existe un visor compatible.

El flujo del PDF es:

```text
productos.jrxml -> compilación -> JRBeanCollectionDataSource
-> llenado con parámetros y productos -> exportación -> byte[] PDF
```

## Seguridad

- `PasswordEncoder` utiliza BCrypt con factor 12.
- `SecurityFilterChain` define las rutas por rol.
- Los formularios POST mantienen CSRF habilitado.
- `sec:authorize` oculta acciones administrativas al rol USER.
- El cierre de sesión utiliza POST e invalida la sesión.
- La página `/acceso-denegado` explica el error 403.

Autenticación responde “quién eres”; autorización decide “qué puedes hacer”. `hasRole("ADMIN")` busca internamente la autoridad `ROLE_ADMIN`.

## Manejo de errores

`ProductoNoEncontradoException` reemplaza el uso inseguro de `findById(id).get()`. El servicio utiliza `orElseThrow`, y existen dos respuestas:

- MVC: página `error/404.html` y estado HTTP 404.
- REST: objeto JSON con fecha, estado, mensaje y ruta.

## Pruebas

Con MySQL iniciado y las variables de entorno configuradas:

```powershell
.\mvnw.cmd test
```

La suite comprueba contexto, servicios, MVC, validación, roles, CSRF, API REST, procedimiento almacenado y los cuatro archivos exportados.

## Documentación para el examen

- [Guía de repaso](docs/GUIA_EXAMEN.md)
- [Versión mínima de 90 minutos](docs/VERSION_MINIMA_90_MINUTOS.md)
- [Simulación final](docs/SIMULACION_EXAMEN.md)
- [Subproyecto mínimo reproducible](version-minima-90-minutos/README.md)

## Capturas pendientes

- Pantalla de login.
- Listado como ADMIN.
- Listado como USER sin botones administrativos.
- Ejemplo de PDF y XLSX generado.

## Autor

Edelson Orihuela — [OJ-Edelsonn](https://github.com/OJ-Edelsonn)

## Uso académico

Proyecto creado con fines educativos. Puede adaptarse y citarse para prácticas académicas; no debe desplegarse en producción sin sustituir los usuarios en memoria, revisar secretos y endurecer la configuración.
