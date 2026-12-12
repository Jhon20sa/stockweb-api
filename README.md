# StockWeb API

Sistema web de control de inventario y acceso para tiendas de cómputo y accesorios tecnológicos en Lima Metropolitana. Este repositorio es el backend: una API REST que consume el front en Angular.

## Qué hace

- **Inventario:** categorías, proveedores y productos, con código, marca, modelo, precio y stock mínimo.
- **Movimientos:** las entradas (compra o reposición) suman stock y las salidas (venta o despacho) lo restan. Cada movimiento guarda el stock antes y después, y con eso se arma el kardex del producto. Una salida sin stock suficiente se rechaza.
- **Alertas:** productos con stock igual o menor al mínimo, y un resumen con el valor del inventario y los movimientos del día.
- **Control de acceso:**
  - El login devuelve un JWT y cada endpoint se protege por rol.
  - Cada intento de inicio de sesión, correcto o fallido, queda registrado con fecha e IP.
  - Un usuario desactivado ya no puede entrar.

## Tecnologías

Java 21, Spring Boot 4.2, Spring Data JPA, Spring Security con JWT, Bean Validation, springdoc (Swagger), SQL Server y Lombok.

## Estructura

```
src/main/java/pe/edu/cibertec/stockwebapi/
├── config/       SecurityConfig (roles y JWT), CorsConfig, OpenApiConfig
├── controller/   endpoints REST
├── dto/          records de request y response, con las validaciones
├── exception/    excepciones y GlobalExceptionHandler (errores en formato ProblemDetail)
├── mapper/       entidad -> DTO
├── model/        entidades JPA
├── repository/   Spring Data JPA
├── security/     JwtService
└── service/      reglas de negocio, con @Transactional
sql/StockWebDB.sql   crea la base de datos, las tablas y los datos de prueba
```

## Cómo levantarlo (Windows con IntelliJ IDEA)

### 1. Base de datos

1. SQL Server tiene que aceptar **autenticación de SQL Server**, con el usuario `sa` u otro.
   - Para activarla en SSMS: clic derecho al servidor, luego Properties, luego Security, y elegir "SQL Server and Windows Authentication mode".
   - Después hay que reiniciar el servicio.
2. El **TCP/IP** tiene que estar habilitado.
   - Se activa en SQL Server Configuration Manager, en SQL Server Network Configuration, luego Protocols, luego TCP/IP, y se pone en Enabled.
   - Después hay que reiniciar el servicio.
3. Abrir `sql/StockWebDB.sql` en SSMS y ejecutarlo completo con F5.
   - Crea la base `StockWebDB` con los datos de prueba.
   - Se puede volver a ejecutar para dejar todo como al inicio.

### 2. Backend

1. En IntelliJ: File, luego Open, elegir la carpeta del proyecto y esperar a que Maven descargue las dependencias.
2. Configurar las variables de entorno:
   - Ir a Run, luego Edit Configurations, luego `StockwebApiApplication`, luego Environment variables.
   - Pegar esto, cambiando la clave por la de su `sa`:

   ```
   DB_PASSWORD=tu_clave_de_sa
   ```

   - Si su SQL Server es una instancia con nombre, como `SQLEXPRESS`, agregar también la URL:

   ```
   DB_URL=jdbc:sqlserver://localhost\SQLEXPRESS;databaseName=StockWebDB;encrypt=true;trustServerCertificate=true
   ```

3. Ejecutar `StockwebApiApplication`. Si en la consola sale `Started StockwebApiApplication`, ya está corriendo en `http://localhost:8080`.

Desde la terminal también se puede, en PowerShell:

```powershell
$env:DB_PASSWORD="tu_clave_de_sa"
.\mvnw.cmd spring-boot:run
```

Variables disponibles:

| variable | por defecto |
|---|---|
| `DB_URL` | `jdbc:sqlserver://localhost:1433;databaseName=StockWebDB;...` |
| `DB_USER` | `sa` |
| `DB_PASSWORD` | vacía |
| `JWT_SECRET` | una clave de desarrollo, cambiarla en producción |
| `CORS_ORIGEN` | `http://localhost:4200` |

### 3. Probar

- Swagger: `http://localhost:8080/swagger-ui.html`.
  1. Ejecutar `POST /api/auth/login`.
  2. Copiar el `token` que devuelve.
  3. Pegarlo en el botón **Authorize**.
- En Postman, el token va en la pestaña Authorization, como tipo Bearer Token.
- Pruebas unitarias: `.\mvnw.cmd test`. No necesitan base de datos.

## Usuarios de prueba

Todos tienen la contraseña `123456`.

| usuario | rol | puede |
|---|---|---|
| `admin` | ADMIN | todo, también usuarios y registro de accesos |
| `almacen` | ALMACENERO | ver inventario y proveedores, registrar entradas y salidas |
| `vendedor` | VENDEDOR | ver inventario y registrar salidas |

## Endpoints

| método y ruta | roles |
|---|---|
| `POST /api/auth/login` | público |
| `GET /api/productos?buscar=&idCategoria=&todos=` | todos |
| `GET /api/productos/{id}` | todos |
| `POST`, `PUT /api/productos/{id}`, `DELETE` (baja lógica), `PUT /{id}/reactivar` | ADMIN |
| `GET /api/categorias` | todos |
| `POST`, `PUT`, `DELETE /api/categorias/{id}` | ADMIN |
| `GET /api/proveedores?todos=` | ADMIN, ALMACENERO |
| `POST`, `PUT`, `DELETE /api/proveedores/{id}` (baja lógica), `PUT /{id}/reactivar` | ADMIN |
| `POST /api/movimientos/entrada` | ADMIN, ALMACENERO |
| `POST /api/movimientos/salida` | todos |
| `GET /api/movimientos?idProducto=&tipo=` | todos |
| `GET /api/movimientos/kardex/{idProducto}` | todos |
| `GET /api/reportes/resumen` | todos |
| `GET /api/reportes/stock-bajo` | todos |
| `GET`, `POST /api/usuarios`, `PUT /{id}/activar`, `PUT /{id}/desactivar` | ADMIN |
| `GET /api/accesos?username=` | ADMIN |

Ejemplo de salida:

```json
POST /api/movimientos/salida
{ "idProducto": 1, "cantidad": 2, "motivo": "Venta", "referencia": "B001-889" }
```

### Reglas que valida la API

- El producto nace con stock 0. El stock solo cambia con entradas y salidas, así el kardex siempre cuadra.
- Una salida mayor al stock da **409** "Stock insuficiente".
- Un producto dado de baja no acepta movimientos.
- No se repiten el código de producto, el RUC ni el nombre de categoría.
- Una categoría con productos no se puede eliminar.
- El admin no puede desactivarse a sí mismo.

### Códigos de respuesta

Todos los errores salen en formato `ProblemDetail`, con `title`, `status` y `detail`. Los de validación traen además `errores`, con el mensaje de cada campo.

| código | cuándo |
|---|---|
| 400 | datos inválidos o JSON mal formado |
| 401 | sin token, token vencido o credenciales incorrectas |
| 403 | el rol no tiene permiso |
| 404 | no existe |
| 409 | regla de negocio, por ejemplo stock insuficiente o un código repetido |
