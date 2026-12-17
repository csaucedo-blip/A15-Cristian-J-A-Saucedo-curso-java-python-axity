# Sistema de Renta de Vehículos

Proyecto de evaluación final de la **Academia Java y Python – Axity**.

Sistema web para que los empleados de una arrendadora gestionen **clientes**, **vehículos**, **rentas** y **devoluciones**, y consulten **reportes** básicos. El acceso se protege con **JWT** y existe un único rol: `EMPLOYEE`.

> **Datos para probar:** entrar a http://localhost:4200 con el empleado **EMP001** y contraseña **empleado123** (ver sección 4.3).
>
> **Documentación técnica:** [`docs/Documentacion_Tecnica.docx`](docs/Documentacion_Tecnica.docx) (Word, con diagramas) y [`docs/documentacion-tecnica.md`](docs/documentacion-tecnica.md). Los diagramas en imagen están en [`docs/diagramas/`](docs/diagramas).

---

## 1. Herramientas utilizadas

| Herramienta | Versión |
|---|---|
| Java | 21 |
| Maven | 3.6.3 o superior |
| Spring Boot | 4.2.0 (Web MVC, Data JPA, Validation, Security) |
| JWT | jjwt 0.12.6 |
| Base de datos | PostgreSQL 17 (en Docker) |
| Docker / Docker Compose | Docker Desktop |
| Node.js | 24 LTS |
| Angular | 22 |
| Pruebas | JUnit 5 + Mockito (backend), Vitest (frontend) |
| Control de versiones | Git + GitHub |

## 2. Estructura del repositorio

```
renta-vehiculos/
├── compose.yaml          # Docker compose de PostgreSQL (el que nos dieron)
├── db/
│   ├── ddl.sql           # Creación de tablas
│   └── dml.sql           # Datos iniciales (empleados, categorías, vehículos, clientes)
├── backend/              # Proyecto Java / Maven / Spring Boot
├── frontend/             # Proyecto Angular
└── docs/
    ├── Documentacion_Tecnica.docx # Documento técnico en Word (accesos, pasos, requerimientos, diagramas)
    ├── documentacion-tecnica.md   # Mismo contenido en Markdown
    └── diagramas/                 # Diagramas en imagen (PNG)
```

## 3. Instrucciones de configuración

### 3.1 Requisitos previos
Tener instalado: Git, Docker Desktop, JDK 21, Maven, Node.js 24 LTS y Angular CLI 22:

```bash
npm install -g @angular/cli@22
```

### 3.2 Levantar la base de datos

Desde la carpeta raíz del proyecto (donde está `compose.yaml`):

```bash
docker compose up -d
```

Esto levanta PostgreSQL 17 en el puerto `5432` con usuario `postgres` y contraseña `admin123`.

Para revisar que esté corriendo: `docker ps` (debe aparecer `java-python-final-project`).

### 3.3 Crear tablas y datos

**No hace falta correr los scripts a mano.** El backend ejecuta automáticamente al arrancar:
- `backend/src/main/resources/schema.sql` → copia de `db/ddl.sql`
- `backend/src/main/resources/data.sql` → copia de `db/dml.sql`

Los scripts usan `IF NOT EXISTS` y `ON CONFLICT DO NOTHING`, por lo que se pueden ejecutar varias veces sin duplicar información.

Si se prefiere ejecutarlos manualmente (por ejemplo con DBeaver o pgAdmin), basta con correr `db/ddl.sql` y después `db/dml.sql`.

## 4. Forma de ejecución

### 4.1 Backend (puerto 8080)

```bash
cd backend
mvn spring-boot:run
```

Para correr las pruebas unitarias:

```bash
cd backend
mvn test
```

### 4.2 Frontend (puerto 4200)

```bash
cd frontend
npm install
ng serve
```

Abrir en el navegador: **http://localhost:4200**

### 4.3 Usuarios de prueba

| Número de empleado | Contraseña | Nombre |
|---|---|---|
| EMP001 | empleado123 | Juan Perez Lopez |
| EMP002 | empleado123 | Maria Gonzalez Ruiz |

## 5. Pasos para probar el aplicativo

1. Levantar la BD (`docker compose up -d`), el backend y el frontend.
2. Entrar a http://localhost:4200 e iniciar sesión con `EMP001` / `empleado123`.
3. **Clientes:** registrar un cliente nuevo. Probar validaciones (teléfono de menos de 10 dígitos, campos vacíos).
4. **Vehículos:** registrar un vehículo; si no se captura tarifa se toma la de la categoría. Probar filtro por estado y mandar un vehículo a mantenimiento.
5. **Rentas → Nueva renta:** elegir cliente y vehículo. Solo aparecen vehículos **DISPONIBLES**; se muestra su estado actual, la tarifa y el total estimado.
6. Revisar en **Vehículos** que el auto rentado ahora aparece como **RENTADO** y ya no se puede rentar otra vez.
7. **Rentas → Registrar devolución:** indicar fecha y cómo regresa el vehículo (bien → DISPONIBLE, con fallas → EN_MANTENIMIENTO). Se calcula el total final.
8. **Reportes:** consultar rentas realizadas (con filtro de fechas), rentas activas y disponibilidad de la flotilla.
9. **Cerrar sesión** y verificar que no se puede entrar a las pantallas sin token.

### Probar el API con Postman (opcional)

1. `POST http://localhost:8080/api/auth/login` con body:
   ```json
   { "employeeNumber": "EMP001", "password": "empleado123" }
   ```
2. Copiar el `token` de la respuesta.
3. En las demás peticiones agregar el header `Authorization: Bearer <token>`.

### Endpoints principales

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/api/auth/login` | Inicio de sesión (público) |
| GET / POST | `/api/customers` | Listar (con `?search=`) / registrar clientes |
| GET / PUT / DELETE | `/api/customers/{id}` | Consultar / editar / eliminar cliente |
| GET | `/api/categories` | Categorías de vehículos |
| GET / POST | `/api/vehicles` | Listar (con `?status=`) / registrar vehículos |
| GET | `/api/vehicles/available` | Consultar disponibilidad |
| GET / PUT / DELETE | `/api/vehicles/{id}` | Consultar / editar / eliminar vehículo |
| PATCH | `/api/vehicles/{id}/status` | Cambiar estado (DISPONIBLE / EN_MANTENIMIENTO) |
| GET / POST | `/api/rentals` | Listar (con `?status=`) / registrar renta |
| POST | `/api/rentals/{id}/return` | Registrar devolución |
| GET | `/api/reports/rentals?from=&to=` | Reporte de rentas realizadas |
| GET | `/api/reports/active-rentals` | Reporte de rentas activas |
| GET | `/api/reports/availability` | Reporte de disponibilidad |

### Problemas conocidos / notas
- Si el puerto 5432 ya está ocupado por otro PostgreSQL instalado en la máquina, hay que detenerlo o cambiar el puerto en `compose.yaml` y en `application.properties`.
- El frontend espera el backend en `http://localhost:8080` (se cambia en `frontend/src/environments/environment.ts`).
- No hay pantalla para administrar empleados ni parámetros; los parámetros del negocio (edad mínima del cliente, días máximos de renta, duración del token) se configuran en `application.properties`, como lo permite el documento de la evaluación.

## 6. Explicación general del sistema

El flujo del negocio es:

**Cliente → Selección de vehículo → Disponibilidad → Renta → Devolución → Liberación del vehículo**

- El empleado inicia sesión y recibe un token JWT válido por 8 horas.
- Registra o busca al cliente (nombre completo, dirección, fecha de nacimiento y teléfono).
- Al crear una renta solo puede escoger vehículos con estado `DISPONIBLE`. Al guardarla, el vehículo cambia a `RENTADO` y ya no se puede asignar a otra renta.
- Al registrar la devolución se indica cómo regresó el vehículo: si está bien queda `DISPONIBLE`; si tiene fallas mecánicas queda `EN_MANTENIMIENTO` y no se puede rentar hasta que se marque como disponible.
- El total se calcula como **días × tarifa diaria** (mínimo 1 día).

**Reglas de negocio principales**
1. Solo se rentan vehículos en estado `DISPONIBLE`.
2. Un vehículo no puede tener dos rentas activas.
3. La fecha de inicio no puede ser anterior a hoy y la de fin no puede ser anterior a la de inicio.
4. Una renta no puede durar más de 30 días (configurable).
5. El cliente debe tener al menos 18 años (configurable).
6. El estado `RENTADO` solo lo asigna el sistema, no se puede poner a mano.
7. No se eliminan clientes ni vehículos que tengan rentas registradas (para conservar el historial).
8. Una renta finalizada no se puede devolver dos veces.

## 7. Arquitectura y patrones de diseño

### Backend (arquitectura en capas)

```mermaid
flowchart LR
    A[Angular] -->|HTTP + JWT| F[JwtAuthenticationFilter]
    F --> C[Controller]
    C -->|DTO| S[Service]
    S --> R[Repository]
    R --> DB[(PostgreSQL)]
    S -.-> M[Mapper]
    C -.-> E[GlobalExceptionHandler]
```

Paquetes de `com.axity.rentavehiculos`:

| Paquete | Responsabilidad |
|---|---|
| `controller` | Recibe las peticiones REST y regresa las respuestas |
| `service` / `service.impl` | Lógica y reglas de negocio |
| `repository` | Acceso a datos con Spring Data JPA |
| `entity` | Entidades JPA que representan las tablas |
| `dto` | Objetos de entrada y salida del API (records) |
| `mapper` | Conversión entidad ↔ DTO |
| `security` | Generación y validación de JWT, filtro de autenticación |
| `config` | Configuración de seguridad y CORS |
| `exception` | Excepciones propias y manejo centralizado de errores |

### Patrones utilizados

| Patrón | Dónde se usa | Para qué |
|---|---|---|
| **Arquitectura en capas (MVC)** | controller → service → repository | Separar responsabilidades |
| **Repository** | `*Repository` (Spring Data JPA) | Aislar el acceso a datos |
| **DTO** | paquete `dto` | No exponer las entidades y validar la entrada |
| **Mapper** | paquete `mapper` | Centralizar la conversión entidad ↔ DTO |
| **Inyección de dependencias** | constructores de servicios y controladores | Bajo acoplamiento y facilitar pruebas con mocks |
| **Interfaz + implementación** | `RentalService` / `RentalServiceImpl` | Los controladores dependen de abstracciones |
| **Chain of Responsibility** | `JwtAuthenticationFilter` dentro de la cadena de filtros de Spring Security | Validar el token antes de llegar al controlador |
| **Singleton** | Beans de Spring (`@Service`, `@Component`) | Una sola instancia administrada por Spring |
| **Controller Advice** | `GlobalExceptionHandler` | Manejo centralizado de errores |
| **Interceptor / Guard** (frontend) | `authInterceptor`, `authGuard` | Agregar el token a cada petición y proteger rutas |

### Principios SOLID
- **S:** cada clase tiene una sola responsabilidad (controller, service, repository, mapper).
- **O:** las reglas de negocio están en servicios; se pueden agregar nuevas implementaciones sin cambiar los controladores.
- **L / I:** interfaces pequeñas por módulo (`CustomerService`, `VehicleService`, `RentalService`, `ReportService`).
- **D:** los controladores reciben interfaces por constructor, no implementaciones concretas.

Los diagramas de flujo, entidad-relación, estados, clases y secuencia están en [`docs/diagramas/`](docs/diagramas), en [`docs/Documentacion_Tecnica.docx`](docs/Documentacion_Tecnica.docx) y en [`docs/documentacion-tecnica.md`](docs/documentacion-tecnica.md).

## 8. Pruebas

- **Backend:** `RentalServiceImplTest`, `VehicleServiceImplTest` y `JwtServiceTest` (JUnit 5 + Mockito). Prueban las reglas de negocio: renta correcta, vehículo no disponible, fechas inválidas, cliente menor de edad, renta mayor a 30 días, devolución correcta, devolución con fallas, renta ya finalizada, placa repetida y validación de token.
- **Frontend:** prueba básica de creación del componente principal (`ng test`).
