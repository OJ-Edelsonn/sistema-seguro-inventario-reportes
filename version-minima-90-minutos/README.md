# Inventario mínimo para examen de 90 minutos

Subproyecto reducido y compilable que reutiliza la base `inventario_seguro`. Conserva JPA, `@ManyToOne`, repositorio, servicio, MVC, Thymeleaf, Spring Security, roles, BCrypt, JSON, CSV y una excepción 404.

## Ejecución

Desde la raíz del repositorio:

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="tu_contraseña"
.\mvnw.cmd -f version-minima-90-minutos\pom.xml spring-boot:run
```

Abre `http://localhost:8081/productos`. Utiliza los mismos usuarios académicos del proyecto principal.

## Alcance intencional

Esta versión omite CRUD completo, interfaz Bootstrap, Excel, XML, JasperReports y procedimiento almacenado. Su propósito es demostrar el núcleo evaluable dentro del tiempo disponible y explicar cómo ampliar cada capa.
