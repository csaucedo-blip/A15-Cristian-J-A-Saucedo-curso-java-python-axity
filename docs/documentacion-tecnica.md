# Documentación técnica – Sistema de Renta de Vehículos

Este documento contiene los pasos previos a la codificación: análisis del negocio, requerimientos, reglas de negocio, modelo de datos, diagramas y pseudocódigo.

---

## 1. Análisis del negocio

Una empresa renta vehículos de forma presencial. El empleado atiende al cliente, consulta qué vehículos están disponibles, registra la renta por un periodo y, al terminar, registra la devolución para que el vehículo vuelva a estar disponible.

**Actores**
- **Empleado (rol EMPLOYEE):** único usuario del sistema. Realiza todas las operaciones.
- **Cliente:** no usa el sistema directamente; el empleado captura sus datos.

**Flujo general**

```mermaid
flowchart LR
    A[Cliente llega] --> B[Seleccion de vehiculo]
    B --> C{Disponible?}
    C -- No --> B
    C -- Si --> D[Registrar renta]
    D --> E[Vehiculo RENTADO]
    E --> F[Devolucion]
    F --> G{Tiene fallas?}
    G -- No --> H[Vehiculo DISPONIBLE]
    G -- Si --> I[Vehiculo EN_MANTENIMIENTO]
```

---

## 2. Requerimientos funcionales

| ID | Requerimiento |
|---|---|
| RF-01 | El empleado debe iniciar sesión con número de empleado y contraseña y obtener un token JWT. |
| RF-02 | Todas las funciones (excepto el login) requieren un token válido con rol EMPLOYEE. |
| RF-03 | Registrar, consultar, buscar por nombre, editar y eliminar clientes (nombre completo, dirección, fecha de nacimiento, teléfono). |
| RF-04 | Registrar, consultar, filtrar por estado, editar y eliminar vehículos (placa, marca, modelo, año, color, categoría, tarifa, estado). |
| RF-05 | Consultar las categorías de vehículos (Económico, Sedán, SUV) con su tarifa base. |
| RF-06 | Cambiar el estado de un vehículo entre DISPONIBLE y EN_MANTENIMIENTO. |
| RF-07 | Consultar la disponibilidad de vehículos. |
| RF-08 | Registrar una renta relacionando cliente, vehículo, empleado y periodo; mostrar el estado actual del vehículo y el total estimado. |
| RF-09 | Registrar la devolución indicando fecha, estado en que regresa el vehículo y observaciones; calcular el total final. |
| RF-10 | Reporte de rentas realizadas (con filtro opcional por fechas) con totales e ingresos. |
| RF-11 | Reporte de rentas activas. |
| RF-12 | Reporte de disponibilidad de la flotilla (disponibles, rentados, en mantenimiento). |

## 3. Requerimientos no funcionales

| ID | Requerimiento |
|---|---|
| RNF-01 | Backend en Java 21 con Maven y Spring Boot; frontend en Angular. |
| RNF-02 | Base de datos relacional PostgreSQL 17 ejecutada con Docker. |
| RNF-03 | Autenticación stateless con JWT (expira en 8 horas). |
| RNF-04 | Contraseñas guardadas con BCrypt. |
| RNF-05 | Validación de datos de entrada y manejo centralizado de errores con un formato de respuesta único. |
| RNF-06 | Pruebas unitarias de las reglas de negocio. |
| RNF-07 | Código versionado en un repositorio público de GitHub. |
| RNF-08 | Se ejecuta completamente en entorno local. |

## 4. Reglas de negocio

| ID | Regla |
|---|---|
| RN-01 | Solo se pueden rentar vehículos con estado DISPONIBLE. |
| RN-02 | Mientras una renta esté activa el vehículo queda RENTADO y no puede asignarse a otra renta. |
| RN-03 | La fecha de inicio no puede ser anterior a la fecha actual. |
| RN-04 | La fecha de fin debe ser igual o posterior a la de inicio. |
| RN-05 | Una renta no puede durar más de 30 días (parámetro `app.rental.max-days`). |
| RN-06 | El cliente debe tener mínimo 18 años (parámetro `app.rental.min-age`). |
| RN-07 | Total = días × tarifa diaria del vehículo. Si se devuelve el mismo día se cobra 1 día. |
| RN-08 | La tarifa se guarda en la renta al momento de crearla (si después cambia la tarifa del vehículo no afecta rentas anteriores). |
| RN-09 | Al devolver, el vehículo queda DISPONIBLE si está bien o EN_MANTENIMIENTO si presenta fallas mecánicas. |
| RN-10 | Un vehículo EN_MANTENIMIENTO no se puede rentar. |
| RN-11 | El estado RENTADO solo lo asigna el sistema al registrar una renta. |
| RN-12 | No se puede cambiar manualmente el estado de un vehículo RENTADO; primero se registra la devolución. |
| RN-13 | La placa del vehículo es única. |
| RN-14 | No se eliminan clientes ni vehículos con rentas registradas. |
| RN-15 | Si no se indica tarifa al registrar un vehículo, se usa la tarifa base de su categoría. |
| RN-16 | Debe existir al menos un empleado en la base de datos (se insertan en el DML). |

---

## 5. Entidades y atributos

| Entidad | Atributos |
|---|---|
| **Employee** | id, employeeNumber (único), fullName, birthDate, phone, password (BCrypt), role, active |
| **Customer** | id, fullName, address, birthDate, phone, createdAt |
| **Category** | id, name (único), description, baseRate |
| **Vehicle** | id, plate (única), brand, model, year, color, dailyRate, status, category |
| **Rental** | id, customer, vehicle, employee, startDate, endDate, dailyRate, estimatedTotal, status, vehicleStatusStart, returnDate, vehicleStatusEnd, finalTotal, returnNotes, createdAt |

**Relaciones**
- Una **categoría** tiene muchos **vehículos** (1:N).
- Un **cliente** puede tener muchas **rentas** (1:N).
- Un **vehículo** puede tener muchas **rentas** en el tiempo, pero solo una activa (1:N).
- Un **empleado** registra muchas **rentas** (1:N).

### Diagrama entidad-relación

```mermaid
erDiagram
    CATEGORY ||--o{ VEHICLE : clasifica
    CUSTOMER ||--o{ RENTAL : solicita
    VEHICLE  ||--o{ RENTAL : se_renta_en
    EMPLOYEE ||--o{ RENTAL : registra

    EMPLOYEE {
        bigint id PK
        varchar employee_number UK
        varchar full_name
        date birth_date
        varchar phone
        varchar password
        varchar role
        boolean active
    }
    CUSTOMER {
        bigint id PK
        varchar full_name
        varchar address
        date birth_date
        varchar phone
        timestamp created_at
    }
    CATEGORY {
        bigint id PK
        varchar name UK
        varchar description
        numeric base_rate
    }
    VEHICLE {
        bigint id PK
        varchar plate UK
        varchar brand
        varchar model
        int year
        varchar color
        numeric daily_rate
        varchar status
        bigint category_id FK
    }
    RENTAL {
        bigint id PK
        bigint customer_id FK
        bigint vehicle_id FK
        bigint employee_id FK
        date start_date
        date end_date
        numeric daily_rate
        numeric estimated_total
        varchar status
        varchar vehicle_status_start
        date return_date
        varchar vehicle_status_end
        numeric final_total
        varchar return_notes
    }
```

### Estados del vehículo

```mermaid
stateDiagram-v2
    [*] --> DISPONIBLE : alta del vehiculo
    DISPONIBLE --> RENTADO : registrar renta
    RENTADO --> DISPONIBLE : devolucion sin fallas
    RENTADO --> EN_MANTENIMIENTO : devolucion con fallas
    DISPONIBLE --> EN_MANTENIMIENTO : cambio manual
    EN_MANTENIMIENTO --> DISPONIBLE : reparado
```

---

## 6. Diagrama de clases (backend, módulo de rentas)

```mermaid
classDiagram
    class RentalController {
        -RentalService rentalService
        +findAll(status) List~RentalResponse~
        +create(RentalRequest, Authentication) RentalResponse
        +registerReturn(id, ReturnRequest) RentalResponse
    }
    class RentalService {
        <<interface>>
        +findAll(status)
        +findById(id)
        +create(request, employeeNumber)
        +registerReturn(id, request)
    }
    class RentalServiceImpl {
        -RentalRepository rentalRepository
        -CustomerRepository customerRepository
        -VehicleRepository vehicleRepository
        -EmployeeRepository employeeRepository
        -int minAge
        -int maxDays
        +calculateDays(start, end)$ long
    }
    class RentalRepository {
        <<interface>>
        +findByStatusOrderByStartDateDesc(status)
        +existsByVehicleIdAndStatus(vehicleId, status)
    }
    class Rental
    class Vehicle
    class Customer
    class Employee
    class RentalMapper {
        +toResponse(Rental)$ RentalResponse
    }

    RentalController --> RentalService
    RentalService <|.. RentalServiceImpl
    RentalServiceImpl --> RentalRepository
    RentalServiceImpl ..> RentalMapper
    Rental --> Vehicle
    Rental --> Customer
    Rental --> Employee
```

## 7. Diagramas de secuencia

### Inicio de sesión (JWT)

```mermaid
sequenceDiagram
    actor E as Empleado
    participant A as Angular
    participant C as AuthController
    participant S as AuthService
    participant DB as PostgreSQL
    E->>A: numero de empleado + contraseña
    A->>C: POST /api/auth/login
    C->>S: login(request)
    S->>DB: buscar empleado
    S->>S: validar contraseña (BCrypt)
    S-->>C: token JWT
    C-->>A: token + datos del empleado
    A->>A: guardar token en localStorage
    Note over A: El interceptor agrega<br/>Authorization: Bearer token<br/>a cada peticion
```

### Registrar renta

```mermaid
sequenceDiagram
    actor E as Empleado
    participant A as Angular
    participant F as JwtFilter
    participant C as RentalController
    participant S as RentalServiceImpl
    participant DB as PostgreSQL
    E->>A: elige cliente, vehiculo y fechas
    A->>F: POST /api/rentals (Bearer token)
    F->>F: validar token
    F->>C: peticion autenticada
    C->>S: create(request, employeeNumber)
    S->>DB: buscar cliente, vehiculo y empleado
    S->>S: validar fechas, edad y estado DISPONIBLE
    alt regla no cumplida
        S-->>A: 400 con mensaje de error
    else todo correcto
        S->>DB: vehiculo = RENTADO
        S->>DB: guardar renta ACTIVA
        S-->>A: 201 renta creada
    end
```

---

## 8. Pseudocódigo

### Registrar renta

```
FUNCION registrarRenta(customerId, vehicleId, fechaInicio, fechaFin, numeroEmpleado)
    cliente  <- buscarCliente(customerId)      SI NO EXISTE -> error 404
    vehiculo <- buscarVehiculo(vehicleId)      SI NO EXISTE -> error 404
    empleado <- buscarEmpleado(numeroEmpleado)

    SI fechaInicio < HOY                         -> error "fecha de inicio no puede ser anterior a hoy"
    SI fechaFin < fechaInicio                    -> error "fecha fin debe ser mayor o igual"
    SI dias(fechaInicio, fechaFin) > MAX_DIAS    -> error "maximo 30 dias"
    SI edad(cliente) < EDAD_MINIMA               -> error "cliente menor de edad"
    SI vehiculo.estado != DISPONIBLE             -> error "vehiculo no disponible"
    SI existeRentaActiva(vehiculo)               -> error "vehiculo ya tiene renta activa"

    dias <- MAXIMO(dias(fechaInicio, fechaFin), 1)
    renta <- nueva Renta
    renta.tarifa          <- vehiculo.tarifa
    renta.totalEstimado   <- dias * vehiculo.tarifa
    renta.estado          <- ACTIVA
    renta.estadoVehiculoInicio <- vehiculo.estado

    vehiculo.estado <- RENTADO
    guardar(vehiculo)
    guardar(renta)
    REGRESAR renta
FIN
```

### Registrar devolución

```
FUNCION registrarDevolucion(rentaId, fechaDevolucion, estadoVehiculo, observaciones)
    renta <- buscarRenta(rentaId)              SI NO EXISTE -> error 404

    SI renta.estado != ACTIVA                  -> error "la renta ya fue finalizada"
    SI fechaDevolucion < renta.fechaInicio     -> error "fecha de devolucion invalida"
    SI estadoVehiculo == RENTADO               -> error "debe quedar DISPONIBLE o EN_MANTENIMIENTO"

    dias <- MAXIMO(dias(renta.fechaInicio, fechaDevolucion), 1)
    renta.fechaDevolucion    <- fechaDevolucion
    renta.estadoVehiculoFin  <- estadoVehiculo
    renta.totalFinal         <- dias * renta.tarifa
    renta.observaciones      <- observaciones
    renta.estado             <- FINALIZADA

    renta.vehiculo.estado <- estadoVehiculo     // se libera o va a mantenimiento
    guardar(renta.vehiculo)
    guardar(renta)
    REGRESAR renta
FIN
```

### Validación del token (filtro JWT)

```
PARA CADA peticion HTTP
    header <- peticion.header("Authorization")
    SI header empieza con "Bearer "
        token <- header sin "Bearer "
        SI firmaValida(token) Y NO expirado(token)
            autenticar(usuario = token.subject, rol = token.role)
    continuar con la peticion
    // Si la ruta es protegida y no hay usuario autenticado -> 401
FIN
```

---

## 9. Diseño técnico

**Backend**
- Spring Boot con capas `controller → service → repository`.
- DTOs como `record` de Java con anotaciones de Bean Validation.
- `GlobalExceptionHandler` (`@RestControllerAdvice`) regresa siempre `{status, message, details, timestamp}`.
- Seguridad stateless: `SecurityFilterChain` + `JwtAuthenticationFilter`; todas las rutas `/api/**` requieren rol `EMPLOYEE` excepto `/api/auth/login`.
- CORS habilitado para `http://localhost:4200`.
- Parámetros del negocio en `application.properties`.

**Frontend**
- Angular con componentes standalone, rutas protegidas con `authGuard` e `authInterceptor` que agrega el token.
- Pantallas: Login, Rentas (nueva renta y devolución), Clientes, Vehículos y Reportes.
- Formularios reactivos con validaciones (campos obligatorios, teléfono de 10 dígitos, etc.).
- Signals para el estado de las pantallas.

**Base de datos**
- PostgreSQL 17 en Docker (`compose.yaml`).
- Restricciones `CHECK` para estados y fechas, llaves foráneas e índices por estado.
