# Product Service

Microservicio REST responsable de administrar los productos financieros asociados a los clientes. Actualmente permite gestionar dos tipos de productos: **cajas de ahorro** y **cuentas corrientes**.

Cada producto se identifica con un `customerId`, que permite consultar los productos de un cliente sin compartir entidades ni relaciones de base de datos con otros microservicios.

## Funcionalidades

- Crear, consultar, listar, actualizar y eliminar productos.
- Consultar todos los productos asociados a un cliente.
- Registrar depósitos y realizar extracciones.
- Generar automáticamente un número de cuenta único de 22 dígitos.
- Validar los datos recibidos y responder con mensajes de error estructurados.
- Publicar el servicio en Eureka para que otros microservicios puedan descubrirlo.

## Tipos de producto

| Tipo | Descripción | Regla de extracción |
|---|---|---|
| `CAJA_DE_AHORRO` | Cuenta con tasa de interés. | No permite extraer más que el saldo disponible. |
| `CUENTA_CORRIENTE` | Cuenta con un límite de descubierto configurable. | Permite utilizar el saldo más el descubierto autorizado. |

## Tecnologías

- Java 21
- Spring Boot 4.1.1
- Spring Web MVC
- Spring Data JPA
- Spring Validation
- Spring Cloud Config Client
- Spring Cloud Netflix Eureka Client
- H2 Database
- Maven

## Arquitectura e integración

El servicio se ejecuta como una aplicación independiente y utiliza dos componentes de infraestructura:

| Componente | Dirección local | Uso |
|---|---|---|
| Config Server | `http://localhost:8888` | Proporciona la configuración externa del servicio. |
| Eureka Server | `http://localhost:8761` | Registra la instancia y permite que otros servicios la descubran. |

El nombre de aplicación registrado es `product-service` y el puerto configurado es `8082`.

La configuración local de la aplicación indica el nombre del servicio y la dirección del Config Server. El resto de las propiedades —puerto, base H2 y dirección de Eureka— se obtiene desde el repositorio remoto de configuración, en el archivo `product-service.yml` y en las propiedades comunes de `application.yml`.

Para que la aplicación pueda iniciar correctamente, Config Server y Eureka deben estar disponibles. El repositorio remoto de configuración debe contener los archivos YAML correspondientes y estar actualizado mediante `commit` y `push`.

## Requisitos previos

- JDK 21 instalado.
- Git.
- Acceso al repositorio remoto de configuración.
- Config Server iniciado en el puerto `8888`.
- Eureka Server iniciado en el puerto `8761`.

La primera ejecución necesita conexión a Internet para descargar las dependencias de Maven.

## Ejecución

Los comandos siguientes se ejecutan desde la carpeta raíz del repositorio que contiene los módulos y el archivo `mvnw` / `mvnw.cmd`.

### Windows (PowerShell)

```powershell
.\mvnw.cmd -pl product-service spring-boot:run
```

### Linux o macOS

```bash
./mvnw -pl product-service spring-boot:run
```

La aplicación quedará disponible en:

```text
http://localhost:8082
```

### Compilar y ejecutar las pruebas

Windows:

```powershell
.\mvnw.cmd -pl product-service clean verify
```

Linux o macOS:

```bash
./mvnw -pl product-service clean verify
```

## Base de datos

El servicio utiliza H2 en memoria, por lo que no es necesario instalar ni configurar un servidor MySQL.

- URL JDBC: `jdbc:h2:mem:productsdb`
- Usuario: `sa`
- Contraseña: vacía
- Consola H2: `http://localhost:8082/h2-console`

La base de datos se crea al iniciar la aplicación y sus datos se pierden al detenerla. Si la base está vacía, se cargan automáticamente cuatro productos de ejemplo asociados a los `customerId` `1`, `2` y `3`.

## API REST

URL base: `http://localhost:8082/products`

| Método | Ruta | Descripción | Respuesta exitosa |
|---|---|---|---|
| `POST` | `/products` | Crea una caja de ahorro o una cuenta corriente. | `201 Created` |
| `GET` | `/products` | Lista todos los productos. | `200 OK` |
| `GET` | `/products/{id}` | Busca un producto por su ID. | `200 OK` |
| `GET` | `/products/customer/{customerId}` | Lista los productos de un cliente. | `200 OK` |
| `PUT` | `/products/{id}` | Actualiza los parámetros permitidos y/o el estado del producto. | `200 OK` |
| `DELETE` | `/products/{id}` | Elimina un producto. | `204 No Content` |
| `POST` | `/products/{id}/deposits?amount={importe}` | Deposita un importe positivo. | `200 OK` |
| `POST` | `/products/{id}/withdrawals?amount={importe}` | Extrae un importe positivo, sujeto al saldo disponible. | `200 OK` |

### Crear una caja de ahorro

`POST http://localhost:8082/products`

```json
{
  "tipo": "CAJA_DE_AHORRO",
  "customerId": 1,
  "saldoInicial": 25000.00,
  "tasaInteres": 30.00
}
```

### Crear una cuenta corriente

`POST http://localhost:8082/products`

```json
{
  "tipo": "CUENTA_CORRIENTE",
  "customerId": 1,
  "saldoInicial": 10000.00,
  "descubierto": 5000.00
}
```

El campo `numero` se genera automáticamente. `tipo`, `customerId` y `saldoInicial` son obligatorios. `customerId` debe ser positivo y `saldoInicial` no puede ser negativo. Los campos `tasaInteres` y `descubierto` pueden omitirse; cuando corresponda, se inicializan en cero.

Los valores admitidos para `tipo` son `CAJA_DE_AHORRO` y `CUENTA_CORRIENTE`.

### Actualizar un producto

`PUT http://localhost:8082/products/{id}`

Para una caja de ahorro:

```json
{
  "tasaInteres": 32.00,
  "activa": true
}
```

Para una cuenta corriente:

```json
{
  "descubierto": 7000.00,
  "activa": true
}
```

Los campos son opcionales. La tasa de interés solo se aplica a cajas de ahorro y el descubierto solo a cuentas corrientes. El tipo de producto y el cliente asociado no se modifican mediante este endpoint.

### Depositar y extraer

Depositar `$1.500` en el producto `1`:

```http
POST http://localhost:8082/products/1/deposits?amount=1500
```

Extraer `$500` del producto `1`:

```http
POST http://localhost:8082/products/1/withdrawals?amount=500
```

El importe debe ser mayor que cero. Una caja de ahorro no puede quedar con saldo negativo. Una cuenta corriente puede utilizar el descubierto configurado, pero no superar ese límite.

### Ejemplo de respuesta

Las operaciones que devuelven un producto responden con un objeto de este formato:

```json
{
  "id": 1,
  "tipo": "CAJA_DE_AHORRO",
  "numero": "0000000000000000000101",
  "saldo": 152300.50,
  "activa": true,
  "customerId": 1,
  "tasaInteres": 30,
  "descubierto": null
}
```

En las cajas de ahorro se informa `tasaInteres` y `descubierto` es `null`. En las cuentas corrientes se informa `descubierto` y `tasaInteres` es `null`.

## Errores y validaciones

Los errores se devuelven con un cuerpo JSON que incluye el código HTTP, un mensaje y la fecha y hora:

```json
{
  "status": 404,
  "message": "No existe un producto con el id 99",
  "timestamp": "2026-11-30T12:00:00Z"
}
```

| Código HTTP | Situación habitual |
|---|---|
| `400 Bad Request` | Datos inválidos, tipo de producto no admitido, importe no positivo o saldo insuficiente. |
| `404 Not Found` | No existe un producto con el ID solicitado. |
| `409 Conflict` | Una restricción de integridad impide guardar el producto. |

## Estructura del módulo

```text
product-service/
└── src/
    ├── main/
    │   ├── java/productservice/
    │   │   ├── config/       # Carga de datos de ejemplo
    │   │   ├── controller/   # Endpoints REST
    │   │   ├── dto/          # Objetos de entrada y salida
    │   │   ├── entity/       # Modelo de productos y cuentas
    │   │   ├── exception/    # Excepciones y respuestas de error
    │   │   ├── mapper/       # Conversión entre DTOs y entidades
    │   │   ├── repository/  # Acceso a datos
    │   │   └── service/      # Reglas de negocio
    │   └── resources/
    │       └── application.yml
    └── test/                # Pruebas automatizadas
```

Nombre de servicio Eureka: `product-service`. Puerto (configurado remotamente): `8082`.
