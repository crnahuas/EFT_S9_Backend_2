# MINIMARKET PLUS - EFT Backend II

Backend para la Evaluacion Final Transversal de Desarrollo Backend II. El proyecto expone una API REST para productos, categorias, carrito, inventario, ventas, detalle de ventas y usuarios, con seguridad JWT por roles, documentacion OpenAPI/Swagger y respuestas HATEOAS.

## Tecnologías

- Java 21 LTS
- Spring Boot 3.4.1
- Spring Web, Spring Data JPA y Spring Security
- Spring HATEOAS
- springdoc-openapi 2.7.0
- JJWT 0.12.6
- H2
- Maven Wrapper

## Ejecución local

```bash
./mvnw spring-boot:run
```

La aplicación utiliza `http://localhost:8081`.

Rutas de documentación:

- Swagger UI: `http://localhost:8081/swagger-ui.html`
- Contrato OpenAPI JSON: `http://localhost:8081/v3/api-docs`

## Acceso de demostracion

Al iniciar una base vacia se crean usuarios locales para probar los recursos protegidos:

| Usuario | Contrasena | Rol | Uso principal |
|---|---|---|---|
| `admin` | `admin123` | `ROLE_ADMIN` | Administracion completa, usuarios, productos y categorias |
| `cajero` | `cajero123` | `ROLE_CAJERO` | Ventas, detalle de ventas e inventario |
| `cliente` | `cliente123` | `ROLE_CLIENTE` | Consulta de productos/categorias y operaciones de carrito |

Para obtener un token:

```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

Las solicitudes protegidas deben enviar:

```text
Authorization: Bearer <token>
```

Las credenciales del administrador pueden reemplazarse sin modificar el codigo:

```bash
export MINIMARKET_ADMIN_USERNAME=otro_usuario
export MINIMARKET_ADMIN_PASSWORD=otra_clave
./mvnw spring-boot:run
```

La firma JWT tambien puede configurarse por entorno:

```bash
export MINIMARKET_JWT_SECRET=una_clave_larga_y_segura_para_hs256
export MINIMARKET_JWT_EXPIRATION_MS=3600000
```

Estas credenciales predeterminadas son solo para la demostracion academica local.

## Recursos documentados

| Recurso | Ruta base | Operaciones | Enlaces HATEOAS |
|---|---|---|---|
| Producto | `/api/productos` | GET, POST, GET por id, PUT y DELETE | `self`, `productos`, `categoria`, `actualizar`, `eliminar` |
| Carrito | `/api/carrito` | GET, POST, GET por id, PUT y DELETE | `self`, `carrito`, `usuario`, `producto`, `actualizar`, `eliminar` |
| Inventario | `/api/inventario` | GET, POST, GET por id, PUT y DELETE | `self`, `inventario`, `producto`, `actualizar`, `eliminar` |
| Usuario | `/api/usuarios` | GET, POST, GET por id, PUT y DELETE | `self`, `usuarios`, `actualizar`, `eliminar` |
| Categoria | `/api/categorias` | GET, POST, GET por id, PUT y DELETE | `self`, `categorias`, `actualizar`, `eliminar` |
| Venta | `/api/ventas` | GET, POST y GET por id | `self`, `ventas`, `usuario` |
| Detalle venta | `/api/detalle-ventas` | GET, POST, GET por id, PUT y DELETE | `self`, `detalle-ventas`, `venta`, `producto`, `actualizar`, `eliminar` |

Los controladores usan `@Operation`, `@Parameter`, `@ApiResponse`, `@ApiResponses`, `mediaType`, ejemplos de cuerpo y respuestas 401/403 en rutas protegidas. Las representaciones se generan mediante `EntityModel`, `CollectionModel` y ensambladores separados para no mezclar la construccion de enlaces con la logica de persistencia. Las eliminaciones devuelven un mensaje enlazado para mantener navegacion HATEOAS.

## Seguridad por roles

| Recurso | ADMIN | CAJERO | CLIENTE |
|---|---|---|---|
| Productos y categorias | GET, POST, PUT, DELETE | GET | GET |
| Carrito | GET, POST, PUT, DELETE | GET, POST, PUT | GET, POST, PUT |
| Inventario | GET, POST, PUT, DELETE | GET, POST, PUT | Sin acceso |
| Ventas y detalle de ventas | GET, POST, DELETE | GET, POST | Sin acceso |
| Usuarios | GET, POST, PUT, DELETE | Sin acceso | Sin acceso |

## Pruebas

```bash
./mvnw test
```

Las pruebas comprueban el arranque del contexto, la publicacion de Swagger UI y `/v3/api-docs`, la presencia de los contratos principales, el esquema `bearerAuth`, los enlaces HATEOAS entre recursos, el login JWT, las respuestas 401/403 y la autorizacion por rol.

Para ejecutar pruebas JUnit y generar cobertura JaCoCo:

```bash
./mvnw verify
```

El build exige al menos 80% de cobertura de lineas. La ejecucion actual alcanza 86.67% de lineas y 84.82% de instrucciones.

El reporte queda disponible en:

- HTML: `target/site/jacoco/index.html`
- XML: `target/site/jacoco/jacoco.xml`
- CSV: `target/site/jacoco/jacoco.csv`

## Evidencias y Postman

- [OpenAPI exportado](docs/evidencias/openapi.json)
- [Coleccion Postman EFT pruebas](docs/postman/Minimarket_EFT_Pruebas.postman_collection.json)
- [Coleccion Postman base](docs/postman/Minimarket_Plus_Semana_8.postman_collection.json)
- [Entorno Postman](docs/postman/Minimarket_Local.postman_environment.json)

Importa la coleccion EFT y el entorno, ejecuta las carpetas en orden y comienza por `2. Autenticacion JWT`. El login guarda los tokens de ADMIN, CAJERO y CLIENTE para validar casos `200`, `401`, `403` y respuestas HATEOAS.
