# Versión mínima reproducible en 90 minutos

La carpeta `version-minima-90-minutos` contiene un segundo proyecto deliberadamente reducido. Conserva solo los elementos que conviene reproducir durante una evaluación:

- `Producto` y `Categoria`.
- Relación `@ManyToOne`.
- `JpaRepository`.
- Servicio y excepción de producto inexistente.
- Listado Thymeleaf.
- Autenticación, roles ADMIN/USER y BCrypt.
- Endpoint JSON.
- Exportación CSV.

## Distribución sugerida de los 90 minutos

| Minutos | Trabajo |
|---:|---|
| 0–10 | Crear proyecto y configurar MySQL. |
| 10–25 | Crear entidades y relación. |
| 25–35 | Repositorio y servicio. |
| 35–50 | Controlador MVC y listado Thymeleaf. |
| 50–65 | Spring Security, usuarios y roles. |
| 65–75 | Endpoint JSON y excepción. |
| 75–82 | CSV. |
| 82–90 | Ejecutar, corregir y explicar el flujo. |

## Estrategia

1. Comienza por un listado funcional; no intentes diseñar toda la interfaz.
2. Usa inyección por constructor.
3. Conserva una relación unidireccional para evitar ciclos JSON.
4. Implementa primero seguridad por rutas; luego oculta elementos de la vista.
5. Si falta tiempo, demuestra CSV y explica que PDF requiere JRXML y más configuración.

## Orden para explicar el código

```text
Producto/Categoria
-> ProductoRepository
-> ProductoService
-> ProductoController
-> productos.html
-> SecurityConfig
-> /api/productos y /reportes/productos.csv
```

## Resultado esperado

Al ejecutar el subproyecto, un usuario autenticado puede abrir `/productos`, consultar `/api/productos` y descargar `/reportes/productos.csv`. El rol ADMIN queda preparado para operaciones de escritura y USER para consulta.
