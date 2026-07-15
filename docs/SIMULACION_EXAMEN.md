# Simulación final de 90 minutos

## Instrucciones

- Tiempo: 90 minutos.
- Responde primero sin consultar la solución.
- Justifica las anotaciones, no solo copies código.
- Ejecuta el proyecto después de cada bloque importante.

## Parte 1: teoría, 20 puntos

1. Diferencia autenticación y autorización.
2. ¿Por qué BCrypt no se considera cifrado?
3. Explica qué protege CSRF.
4. Diferencia `@Controller` y `@RestController`.
5. ¿Qué representa el lado propietario de `@ManyToOne`?
6. Diferencia `Content-Type` y `Content-Disposition`.
7. ¿Por qué `findById(id).get()` es una mala opción?
8. Explica `inline` frente a `attachment`.
9. ¿Qué función cumple `@Transactional`?
10. Describe el flujo de JasperReports.

## Parte 2: completar código, 25 puntos

Completa la relación:

```java
// Faltan tres anotaciones
private Categoria categoria;
```

Completa el repositorio:

```java
public interface ProductoRepository extends __________<Producto, Long> {
    List<Producto> __________________________(String nombre);
}
```

Completa el manejo seguro:

```java
return productoRepository.findById(id)
        .________________(() -> new ProductoNoEncontradoException(id));
```

Completa la regla de seguridad:

```java
.requestMatchers("/productos/nuevo", "/productos/editar/**")
.________________("ADMIN")
```

Completa el endpoint:

```java
@___________("/api/productos")
public List<Producto> listar() {
    return productoService.listarTodos();
}
```

## Parte 3: encontrar errores, 25 puntos

Explica y corrige cada caso:

```java
Producto producto = repository.findById(id).get();
```

```java
@PostMapping("/eliminar/{id}")
public String eliminar(@PathVariable Long id) {
    repository.deleteById(id);
    return "redirect:/productos";
}
```

```java
.requestMatchers("/productos/**").hasAnyRole("ADMIN", "USER")
.requestMatchers("/productos/eliminar/**").hasRole("ADMIN")
```

Explica el riesgo de escribir directamente la contraseña de MySQL en `application.properties`.

```java
http.csrf(csrf -> csrf.disable());
```

## Parte 4: flujo y aplicación, 30 puntos

1. Dibuja el recorrido de `GET /productos/detalle/5`.
2. Explica qué ocurre si el producto 5 no existe en MVC y en REST.
3. Escribe los encabezados necesarios para descargar `productos.csv`.
4. Explica cómo probarías que USER no puede eliminar.
5. Indica las etapas para convertir una lista de productos en XLSX.
6. Indica las etapas para convertir la misma lista en PDF con JRXML.

---

## Solucionario resumido

1. Autenticación identifica; autorización verifica permisos.
2. BCrypt es un hash unidireccional con salt y costo configurable.
3. CSRF impide que otro sitio fuerce operaciones usando una sesión válida.
4. `@Controller` devuelve vistas; `@RestController` serializa el cuerpo.
5. `Producto` contiene la clave foránea mediante `@JoinColumn`.
6. `Content-Type` describe el cuerpo; `Content-Disposition` indica cómo presentarlo.
7. `get()` lanza una excepción genérica; `orElseThrow` comunica el dominio.
8. `inline` muestra; `attachment` descarga.
9. Agrupa operaciones atómicas y administra commit/rollback.
10. JRXML, compilación, datasource, llenado, exportación y respuesta.

Relación correcta:

```java
@NotNull
@ManyToOne(optional = false)
@JoinColumn(name = "id_categoria", nullable = false)
private Categoria categoria;
```

Repositorio y servicio:

```java
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findByNombreContainingIgnoreCase(String nombre);
}

return productoRepository.findById(id)
        .orElseThrow(() -> new ProductoNoEncontradoException(id));
```

Seguridad y REST:

```java
.hasRole("ADMIN")

@GetMapping("/api/productos")
```

En las reglas de seguridad, la ruta de eliminación debe aparecer antes de `/productos/**`. El controlador debe llamar al servicio, la contraseña debe venir de una variable de entorno y CSRF debe permanecer habilitado.

Encabezados CSV:

```text
Content-Type: text/csv;charset=UTF-8
Content-Disposition: attachment; filename="productos.csv"
```

Una prueba de rol usa `@WithMockUser(roles = "USER")` y espera HTTP 403. Para un POST administrativo también se agrega `csrf()` cuando se quiere probar la autorización y no el rechazo CSRF.
