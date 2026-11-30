# Ecosistema FinTech de Microservicios

Proyecto integrador de la Diplomatura en Desarrollo de Software FinTech: IA y Microservicios. Parte de `Proyecto-api-fintech`: los antiguos `Usuario` pasan a ser clientes y las cajas de ahorro/cuentas corrientes se administran como productos bancarios en un servicio independiente.

## Arquitectura

```text
                 Repositorio Git remoto (este proyecto)
                       /config-repo/*.yml
                              |
                       Config Server :8888
                         /           \
             customer-service     product-service
                  :8081                 :8082
                    |                    ^
                    +------ Feign ------+
                         (Eureka)
                            |
                       Eureka :8761

 customer-service y product-service se registran en Eureka.
 customer-service descubre product-service por su nombre lógico;
 no utiliza una URL fija ni una IP codificada.
```

| Aplicación | Puerto | Responsabilidad |
|---|---:|---|
| `config-server` | 8888 | Lee la configuración externa desde el repositorio Git remoto, dentro de `config-repo/`. |
| `eureka-server` | 8761 | Registro y descubrimiento de microservicios. |
| `customer-service` | 8081 | Alta, consulta y actualización de clientes; consulta sus productos mediante Feign. |
| `product-service` | 8082 | Alta, consulta, actualización y movimientos de productos/cuentas bancarias. |

Cada aplicación Spring Boot tiene su propio `pom.xml` y puede ejecutarse de manera independiente. El `pom.xml` raíz solo agrupa los cuatro módulos para simplificar la compilación.

## Requisitos

- JDK 21.
- Git.
- Conexión a Internet en la primera compilación para descargar Maven y dependencias.
- Una cuenta Git (por ejemplo, GitHub) para publicar este repositorio y que Config Server lea los YAML remotos.

Se usa H2 en memoria en ambos servicios de negocio para que el proyecto pueda ejecutarse sin instalar MySQL. Los datos de prueba se cargan automáticamente al iniciar cada servicio si su base está vacía. Los importes monetarios se modelan con `BigDecimal`. Como no se utiliza MySQL en esta versión, no hay credenciales de MySQL que configurar ni contraseñas reales dentro de los YAML.

## Configuración obligatoria del repositorio remoto

1. Subí **la carpeta raíz completa** a un repositorio Git remoto (por ejemplo, GitHub), incluyendo `config-repo/`.
2. En la terminal desde la carpeta raíz, antes de iniciar Config Server, definí la URL del repositorio:

   **Windows PowerShell**
   ```powershell
   $env:CONFIG_GIT_URI = "https://github.com/TU_USUARIO/TU_REPOSITORIO.git"
   ```

   **Git Bash / Linux / macOS**
   ```bash
   export CONFIG_GIT_URI="https://github.com/TU_USUARIO/TU_REPOSITORIO.git"
   ```

3. La rama configurada por defecto es `main`. Si usás otra, definí también `CONFIG_GIT_BRANCH` con el nombre exacto de esa rama.
4. El repositorio puede ser público para evitar credenciales. No subas contraseñas ni tokens al repositorio. En este proyecto no hacen falta credenciales de base de datos.

Config Server utiliza `search-paths: config-repo`, por lo que busca allí `application.yml`, `customer-service.yml` y `product-service.yml`. Los archivos deben estar confirmados (commit) y subidos (push) al remoto antes de pedir la configuración.

## Compilar

Desde la carpeta raíz:

```bash
./mvnw clean package
```

En Windows:

```powershell
.\mvnw.cmd clean package
```

También se puede compilar una aplicación individual con `./mvnw -pl customer-service package` (o reemplazar por `product-service`, `eureka-server` o `config-server`).

## Orden de arranque

Los servicios deben iniciarse en este orden:

1. Config Server.
2. Eureka Server.
3. Product Service.
4. Customer Service.

Abrí cuatro terminales desde la carpeta raíz:

```bash
./mvnw -pl config-server spring-boot:run
./mvnw -pl eureka-server spring-boot:run
./mvnw -pl product-service spring-boot:run
./mvnw -pl customer-service spring-boot:run
```

En Windows reemplazá `./mvnw` por `./mvnw.cmd`.

## Verificaciones de infraestructura

- Config Server: `GET http://localhost:8888/customer-service/default`. En `propertySources` debe aparecer el archivo `customer-service.yml`.
- Config Server: `GET http://localhost:8888/product-service/default`. En `propertySources` debe aparecer `product-service.yml`.
- Eureka Dashboard: `http://localhost:8761`. Deben aparecer `CUSTOMER-SERVICE` y `PRODUCT-SERVICE`.
- Product Service directo: `GET http://localhost:8082/products/customer/1`.
- Integración completa: `GET http://localhost:8081/customers/1/products`.

Después de iniciar ambos servicios de negocio, Eureka puede tardar unos segundos en registrar las instancias. Si Feign responde temporalmente `503`, verificá el dashboard de Eureka y volvé a probar cuando aparezca `PRODUCT-SERVICE`.

## Endpoints

### customer-service (`http://localhost:8081`)

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/customers` | Registra un cliente. |
| `GET` | `/customers` | Lista clientes. |
| `GET` | `/customers/{id}` | Consulta un cliente. |
| `PUT` | `/customers/{id}` | Actualiza nombre, apellido, documento, email y estado. |
| `GET` | `/customers/{id}/products` | Verifica el cliente y consulta sus productos en product-service mediante Feign + Eureka. |

Ejemplo de alta:

```json
{
  "nombre": "Lucía",
  "apellido": "Pérez",
  "documento": "40111222",
  "email": "lucia.perez@example.com"
}
```

### product-service (`http://localhost:8082`)

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/products` | Crea una caja de ahorro o cuenta corriente para un `customerId`. |
| `GET` | `/products` | Lista todos los productos. |
| `GET` | `/products/{id}` | Consulta un producto. |
| `GET` | `/products/customer/{customerId}` | Lista los productos asociados a un cliente (endpoint consumido por Feign). |
| `PUT` | `/products/{id}` | Actualiza la tasa de interés, el descubierto o el estado activo, según el tipo. |
| `DELETE` | `/products/{id}` | Elimina un producto. |
| `POST` | `/products/{id}/deposits?amount=1500` | Deposita un importe positivo. |
| `POST` | `/products/{id}/withdrawals?amount=500` | Extrae un importe si el saldo/regla del producto lo permite. |

Ejemplo de creación de caja de ahorro:

```json
{
  "tipo": "CAJA_DE_AHORRO",
  "customerId": 1,
  "saldoInicial": 25000.00,
  "tasaInteres": 30.0
}
```

Ejemplo de creación de cuenta corriente:

```json
{
  "tipo": "CUENTA_CORRIENTE",
  "customerId": 1,
  "saldoInicial": 10000.00,
  "descubierto": 5000.00
}
```

Los valores permitidos para `tipo` son `CAJA_DE_AHORRO` y `CUENTA_CORRIENTE`. La caja de ahorro no permite saldo negativo; la cuenta corriente puede utilizar el descubierto configurado. Para actualizar una caja, enviá por ejemplo `{ "tasaInteres": 32 }`; para una cuenta corriente, `{ "descubierto": 7000 }`.

## Ejemplo de recorrido completo

Con los datos iniciales, el cliente `1` tiene productos de ejemplo:

```bash
curl http://localhost:8081/customers/1/products
```

Alta de otro cliente:

```bash
curl -X POST http://localhost:8081/customers \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Lucía","apellido":"Pérez","documento":"40111222","email":"lucia.perez@example.com"}'
```

Creación de un producto para ese cliente (reemplazá `4` por el id devuelto por el alta):

```bash
curl -X POST http://localhost:8082/products \
  -H "Content-Type: application/json" \
  -d '{"tipo":"CAJA_DE_AHORRO","customerId":4,"saldoInicial":25000,"tasaInteres":30}'
```

## Diseño y manejo de errores

- Separación por capas: `controller`, `service`, `repository`, `entity`, `dto`, `mapper`, `client` y `exception`.
- Los controladores reciben/devuelven DTOs; las entidades JPA no se exponen directamente.
- Los mappers manuales convierten DTO <-> entidad.
- Los importes monetarios (`saldo`, `descubierto`, `tasaInteres` y movimientos) usan `BigDecimal`, evitando errores de precisión de `double`.
- Los DTOs de entrada (`CustomerRequestDTO`, `ProductRequestDTO` y `ProductUpdateDTO`) concentran las validaciones; los controladores usan `@Valid`.
- Las excepciones de dominio se lanzan desde los servicios y se traducen a respuestas HTTP con cuerpo (`status`, `message` y `timestamp`) mediante `@RestControllerAdvice`.
- Los fallos al comunicarse con `product-service` se registran con SLF4J y se traducen a `503 Service Unavailable`.
- Si product-service no está disponible, customer-service responde `503 Service Unavailable`; si el cliente no existe, responde `404 Not Found`.
- El cliente Feign declara `@FeignClient(name = "product-service")` sin `url`, por lo que el balanceo y descubrimiento dependen de Eureka.

## Estructura

```text
fintech-microservices/
├── config-server/
├── eureka-server/
├── product-service/
├── customer-service/
├── config-repo/
│   ├── application.yml
│   ├── customer-service.yml
│   └── product-service.yml
├── mvnw / mvnw.cmd
└── pom.xml
```

## Alcance

Se implementa el núcleo requerido por la actividad: los dos servicios, Feign, Eureka y Config Server con configuración externa en Git remoto. JWT, roles y MySQL quedan fuera porque la consigna los presenta como opcionales que no afectan la nota.
