# Guía de repaso para el examen

## Clasificación de contenidos

### A. Esenciales: debo poder escribirlos sin ayuda

- Flujo `Controller -> Service -> Repository -> MySQL`.
- `@Entity`, `@Id`, `@GeneratedValue`, `@ManyToOne` y `@JoinColumn`.
- `JpaRepository`, inyección por constructor y `orElseThrow`.
- `SecurityFilterChain`, BCrypt, roles y CSRF.
- `@Controller`, `@RestController`, `@Valid` y `BindingResult`.

### B. Importantes: debo comprenderlos y puedo consultar sintaxis

- Consultas derivadas y consultas nativas.
- `ResponseEntity`, `Content-Type` y `Content-Disposition`.
- `@ControllerAdvice` y `@RestControllerAdvice`.
- Construcción de CSV, workbook XLSX y representación XML.
- Pruebas con MockMvc, `@WithMockUser` y `csrf()`.

### C. Ampliaciones: no necesito memorizar todos sus detalles

- Sintaxis completa de JRXML.
- Estilos avanzados de Apache POI.
- Configuración interna de JasperReports.
- Procedimientos almacenados complejos.
- Automatización avanzada de GitHub.

## Flujo completo

1. El navegador solicita una ruta.
2. Spring Security autentica al usuario y verifica el rol.
3. El controlador recibe parámetros o un formulario.
4. Validation crea errores en `BindingResult` si los datos son inválidos.
5. El servicio aplica reglas y delimita transacciones.
6. El repositorio ejecuta SQL mediante JPA.
7. El controlador devuelve una vista, JSON o bytes con encabezados HTTP.
8. Un `ControllerAdvice` transforma excepciones conocidas.

## Diferencias que suelen preguntarse

| Concepto | Respuesta corta |
|---|---|
| Autenticación | Confirma la identidad del usuario. |
| Autorización | Decide si puede ejecutar una acción. |
| Rol | Agrupación conceptual, por ejemplo ADMIN. |
| Autoridad | Valor interno, por ejemplo `ROLE_ADMIN`. |
| Hashing | Transformación unidireccional; BCrypt se usa para contraseñas. |
| Cifrado | Transformación reversible usando una clave. |
| `@Controller` | Normalmente devuelve nombres de vistas. |
| `@RestController` | Escribe el cuerpo HTTP, normalmente JSON. |
| `inline` | El navegador intenta mostrar el archivo. |
| `attachment` | El navegador propone descargarlo. |

## Fases 7 y 8: seguridad

Comprobación:

- [x] Dependencias Security y Thymeleaf Extras agregadas.
- [x] Usuarios ADMIN y USER configurados en memoria.
- [x] Contraseñas almacenadas como hashes BCrypt.
- [x] Rutas y vistas restringidas según rol.
- [x] Login, logout, 403 y CSRF funcionando.

Lo que debo recordar para el examen:

1. `PasswordEncoder` compara el texto ingresado con el hash.
2. Las reglas más específicas deben declararse antes que `/productos/**`.
3. `hasRole("ADMIN")` añade el prefijo `ROLE_` internamente.
4. CSRF protege operaciones que modifican datos usando un token.
5. Ocultar un botón no reemplaza la autorización del servidor.

## Fase 9: excepciones

Comprobación:

- [x] `ProductoNoEncontradoException` creada.
- [x] MVC devuelve una página 404.
- [x] REST devuelve un JSON 404.
- [x] `findById().orElseThrow()` utilizado.

Lo que debo recordar para el examen:

1. `Optional.get()` falla sin explicar el registro buscado.
2. La excepción personalizada comunica el problema del dominio.
3. `@ControllerAdvice` centraliza errores de vistas.
4. `@RestControllerAdvice` centraliza errores de API.
5. El estado HTTP debe coincidir con el error real.

## Fase 10: REST y JSON

Comprobación:

- [x] Listado JSON disponible.
- [x] Consulta individual disponible.
- [x] `ResponseEntity` utilizado.
- [x] API protegida para usuarios autenticados.

Lo que debo recordar para el examen:

1. `@RestController` equivale a `@Controller + @ResponseBody`.
2. Jackson convierte objetos Java a JSON.
3. `ResponseEntity` controla estado, encabezados y cuerpo.
4. `@PathVariable` extrae un dato de la ruta.
5. Una API debe responder 404 cuando el recurso no existe.

## Fases 11 a 13: CSV, XLSX y XML

Comprobación:

- [x] CSV UTF-8 generado y escapado.
- [x] XLSX creado con Apache POI.
- [x] XML creado con Jackson XML.
- [x] Content-Type y nombre de archivo configurados.

Lo que debo recordar para el examen:

1. Todos los formatos pueden salir de la misma lista de productos.
2. CSV es texto; XLSX es un libro binario comprimido.
3. POI usa `Workbook -> Sheet -> Row -> Cell`.
4. XML usa etiquetas anidadas y un elemento raíz.
5. `Content-Disposition: attachment` solicita descarga.

## Fase 14: JasperReports

Comprobación:

- [x] Dependencias de núcleo y PDF agregadas.
- [x] Plantilla `productos.jrxml` creada.
- [x] Parámetro de fecha y fields definidos.
- [x] `JRBeanCollectionDataSource` utilizado.
- [x] PDF generado y validado.

Lo que debo recordar para el examen:

1. JRXML describe la estructura visual del reporte.
2. Los fields deben coincidir con getters del bean.
3. Los parámetros son valores externos, como la fecha de generación.
4. El flujo es compilar, llenar y exportar.
5. El datasource entrega los productos a la banda `detail`.

## Fase 15: procedimiento almacenado

Comprobación:

- [x] `SP_LISTAR_PRODUCTOS` creado automáticamente.
- [x] Consulta nativa `CALL` agregada al repositorio.
- [x] Servicio y endpoint integrados.
- [x] Ejecución comprobada contra MySQL.

Lo que debo recordar para el examen:

1. Un procedimiento almacena SQL dentro de MySQL.
2. `nativeQuery = true` permite usar sintaxis propia de la base.
3. El resultado debe tener columnas compatibles con la entidad.
4. El controlador no debe llamar al repositorio directamente.
5. Para este proyecto el procedimiento solo hace un `SELECT`.

## Fases 16 y 17: pruebas y Git

Comprobación:

- [x] Pruebas MVC, REST, seguridad y reportes creadas.
- [x] Datos temporales revertidos con transacciones.
- [x] `.gitignore` protege secretos y archivos generados.
- [x] README y configuración de ejemplo creados.

Lo que debo recordar para el examen:

1. Una prueba debe comprobar resultado y no solo ejecutar código.
2. `@WithMockUser` simula roles.
3. Los POST protegidos necesitan `csrf()` en MockMvc.
4. `target/` y credenciales no se publican.
5. Los commits deben describir una unidad de trabajo.

## Anotaciones esenciales

| Anotación | Uso |
|---|---|
| `@Entity` | Clase persistente. |
| `@ManyToOne` | Muchos productos pertenecen a una categoría. |
| `@Repository` | Estereotipo de persistencia; Spring Data lo incorpora en sus repositorios. |
| `@Service` | Lógica de negocio. |
| `@Transactional` | Define una unidad de trabajo. |
| `@Controller` | Controlador MVC. |
| `@RestController` | Controlador REST. |
| `@GetMapping` | Atiende GET. |
| `@PostMapping` | Atiende POST. |
| `@Valid` | Ejecuta Bean Validation. |
| `@ControllerAdvice` | Maneja excepciones MVC de forma transversal. |
| `@Bean` | Registra un objeto administrado por Spring. |

## Checklist antes del examen

- [ ] Puedo explicar el flujo completo sin mirar el código.
- [ ] Puedo escribir una entidad con `@ManyToOne`.
- [ ] Puedo crear un `JpaRepository` y un servicio con `orElseThrow`.
- [ ] Puedo distinguir ADMIN y USER en `SecurityFilterChain`.
- [ ] Puedo crear una ruta JSON y una descarga CSV.
- [ ] Puedo explicar BCrypt y CSRF.
- [ ] Puedo interpretar un error 404, 403 y 500.
- [ ] Puedo ejecutar el proyecto y las pruebas desde Maven.
