# Diagramas de Arquitectura Backend

## 🏗️ Diagrama de Capas - Visión General

```mermaid
graph TB
    Client["🖥️ Cliente HTTP/REST"]
    
    subgraph "CAPA DE PRESENTACIÓN"
        RestAPI["REST API Endpoints"]
        Controller["Controllers<br/>@Path, @GET, @POST, etc"]
    end
    
    subgraph "CAPA DE LÓGICA DE NEGOCIO"
        Service["Services<br/>Validaciones<br/>Reglas de Negocio"]
    end
    
    subgraph "CAPA DE ACCESO A DATOS"
        GenericDAO["GenericDAO&lt;T, ID&gt;<br/>CRUD Genérico"]
        SpecificDAO["DAOs Específicos<br/>Consultas Custom"]
    end
    
    subgraph "CAPA DE MODELOS"
        Entity["JPA Entities<br/>@Entity, @Column"]
    end
    
    subgraph "CAPA DE PERSISTENCIA"
        DB["MySQL Database"]
    end
    
    Util["🔧 JpaUtil<br/>EntityManager"]
    
    Client -->|HTTP| RestAPI
    RestAPI --> Controller
    Controller -->|Valida| Service
    Service -->|CRUD| GenericDAO
    Service -->|Consultas| SpecificDAO
    GenericDAO -->|Mapea| Entity
    SpecificDAO -->|Mapea| Entity
    Entity -->|JPA| DB
    GenericDAO -.->|Obtiene| Util
    SpecificDAO -.->|Obtiene| Util
    Util -.->|Gestiona| Entity
```

---

## 🔄 Flujo de una Solicitud REST

```mermaid
sequenceDiagram
    participant Client as Cliente
    participant Ctrl as Controller
    participant Svc as Service
    participant DAO as DAO
    participant JPA as JPA Util
    participant DB as MySQL

    Client->>Ctrl: GET /productos/1
    Ctrl->>Ctrl: @GET @Path{id}
    Ctrl->>Svc: obtenerProducto(1)
    Svc->>Svc: Validar ID
    Svc->>DAO: findById(1)
    DAO->>JPA: getEntityManager()
    DAO->>DB: SELECT * FROM productos WHERE id=1
    DB-->>DAO: Producto{id:1, nombre:...}
    DAO-->>Svc: Producto
    Svc-->>Ctrl: Producto
    Ctrl->>Ctrl: Response.ok(producto)
    Ctrl-->>Client: HTTP 200 + JSON
```

---

## 📊 Relación entre Capas - Ejemplo Producto

```mermaid
graph LR
    subgraph "REST API"
        GET["GET /productos/{id}"]
    end
    
    subgraph "Controller"
        PC["ProductoController<br/>obtenerPorId"]
    end
    
    subgraph "Service"
        PS["ProductoService<br/>obtenerProducto"]
    end
    
    subgraph "DAO"
        PD["ProductoDAO<br/>findById"]
        GD["GenericDAO<br/>findById"]
    end
    
    subgraph "Entity"
        PE["Producto<br/>@Entity"]
    end
    
    subgraph "BD"
        TB["Tabla: productos"]
    end
    
    GET -->|@Path| PC
    PC -->|service.| PS
    PS -->|dao.| PD
    PD -->|extends| GD
    GD -->|map to| PE
    PE -->|persist| TB
```

---

## 🔗 Interconexión de Entidades

```mermaid
erDiagram
    PRODUCTO ||--o{ PROVEEDOR : "belongs_to"
    PRODUCTO ||--o{ PEDIDO : "contains"
    PEDIDO ||--o{ CLIENTE : "placed_by"
    PEDIDO ||--o{ DETALLE_PEDIDO : "has"
    DETALLE_PEDIDO ||--o{ PRODUCTO : "references"
    PEDIDO ||--o{ HISTORIAL_ENTREGA : "tracked_by"
    
    PRODUCTO {
        long id_producto PK
        string nombre
        string descripcion
        decimal precio
        int stock
        long id_proveedor FK
    }
    
    PROVEEDOR {
        long id_proveedor PK
        string nombre
        string contacto
        string telefono
    }
    
    CLIENTE {
        long id_cliente PK
        string nombre
        string email
        string direccion
    }
    
    PEDIDO {
        long id_pedido PK
        long id_cliente FK
        datetime fecha_pedido
        decimal total
    }
    
    DETALLE_PEDIDO {
        long id_detalle PK
        long id_pedido FK
        long id_producto FK
        int cantidad
        decimal precio_unitario
    }
    
    HISTORIAL_ENTREGA {
        long id_historial PK
        long id_pedido FK
        datetime fecha_entrega
        string estado
    }
```

---

## 🎯 Patrón MVC-DAO

```mermaid
graph TB
    subgraph "VIEW LAYER"
        HTML["HTML + JS Frontend"]
    end
    
    subgraph "CONTROLLER LAYER"
        REST["REST Endpoints"]
        REQ["Request Handling"]
        RES["Response Formatting"]
    end
    
    subgraph "MODEL LAYER"
        BUS["Business Logic"]
        VAL["Validation"]
        ORQ["Orchestration"]
    end
    
    subgraph "DAO LAYER"
        CRUD["CRUD Operations"]
        QUERY["Custom Queries"]
        TX["Transaction Mgmt"]
    end
    
    subgraph "PERSISTENCE"
        ORM["JPA/Hibernate"]
        SQL["SQL Generation"]
    end
    
    subgraph "DATABASE"
        MYSQL["MySQL"]
    end
    
    HTML -->|HTTP| REST
    REST --> REQ
    REQ --> BUS
    BUS --> VAL
    VAL --> ORQ
    ORQ --> CRUD
    ORQ --> QUERY
    CRUD --> TX
    QUERY --> TX
    TX --> ORM
    ORM --> SQL
    SQL --> MYSQL
    
    MYSQL -->|Data| SQL
    SQL -->|Results| ORM
    ORM -->|Objects| TX
    TX -->|Return| QUERY
    TX -->|Return| CRUD
    CRUD -->|Results| ORQ
    QUERY -->|Results| ORQ
    ORQ -->|Response| RES
    RES -->|JSON| REST
    REST -->|HTTP 200| HTML
```

---

## 📈 Patrón de Responsabilidad

```mermaid
graph TD
    REQ["Request del Cliente"]
    
    REQ --> C["🔷 CONTROLLER<br/>Responsabilidad:<br/>- Recibir petición<br/>- Parsear parámetros<br/>- Llamar Service<br/>- Construir Response"]
    
    C --> S["🟦 SERVICE<br/>Responsabilidad:<br/>- Validar entrada<br/>- Lógica de negocio<br/>- Orquestar DAOs<br/>- Manejo excepciones"]
    
    S --> D["🔶 DAO<br/>Responsabilidad:<br/>- CRUD operations<br/>- Consultas custom<br/>- Transacciones<br/>- Mapping JPA"]
    
    D --> E["🟨 ENTITY<br/>Responsabilidad:<br/>- Representar tabla<br/>- Relaciones<br/>- Serialización JSON"]
    
    E --> BD["💾 DATABASE<br/>Responsabilidad:<br/>- Persistencia<br/>- ACID<br/>- Integridad"]
    
    style C fill:#4A90E2
    style S fill:#4A90FF
    style D fill:#FF8A50
    style E fill:#F5D547
    style BD fill:#7F8C8D
```

---

## 🔐 Flujo de Transacción ACID

```mermaid
graph LR
    A["Atomicidad<br/>Todo o nada"]
    C["Consistencia<br/>Estado válido"]
    I["Aislamiento<br/>Transacciones independientes"]
    D["Durabilidad<br/>Persistencia garantizada"]
    
    TX["Transacción<br/>JPA"]
    
    TX --> A
    TX --> C
    TX --> I
    TX --> D
    
    IMPL["EntityManager.begin()<br/>EntityManager.commit()<br/>EntityManager.rollback()"]
    
    TX -.->|Implementado por| IMPL
```

---

## 🚀 Pipeline de Deployment

```mermaid
graph LR
    SRC["Source Code<br/>Java"]
    MAVEN["Maven Build<br/>pom.xml"]
    COMPILE["Compile & Test"]
    PKG["Package WAR"]
    APP["Application<br/>GestionInventarios-1.0<br/>-SNAPSHOT.war"]
    TOMCAT["Tomcat Server"]
    RUN["Running App<br/>http://localhost:8080"]
    
    SRC --> MAVEN
    MAVEN --> COMPILE
    COMPILE --> PKG
    PKG --> APP
    APP --> TOMCAT
    TOMCAT --> RUN
```

---

## 📦 Dependencias Principales

```mermaid
graph TD
    APP["GestionInventarios"]
    
    APP --> JAKARTA["Jakarta EE 10"]
    APP --> JERSEY["Jersey 3.1.1<br/>JAX-RS Implementation"]
    APP --> HIBERNATE["Hibernate 6.2<br/>JPA Provider"]
    APP --> MYSQL["MySQL Driver 8.0"]
    
    JAKARTA --> JAKARTAWS["Jakarta REST API"]
    JAKARTA --> JAKARTAEE["Jakarta EE Core"]
    
    JERSEY --> JERSEYCORE["Jersey Core"]
    JERSEY --> JERSEYSERVLET["Jersey Servlet"]
    
    HIBERNATE --> JPA["JPA Specification"]
    HIBERNATE --> HIBERNATE_CORE["Hibernate Core"]
    
    style APP fill:#FF6B6B
    style JAKARTA fill:#4ECDC4
    style JERSEY fill:#45B7D1
    style HIBERNATE fill:#96CEB4
    style MYSQL fill:#FFEAA7
```

---

## 🔄 Ciclo de Vida de una Entidad JPA

```mermaid
stateDiagram-v2
    [*] --> Transient: new Entidad()
    Transient --> Managed: em.persist()
    Managed --> Detached: em.close()
    Detached --> Managed: em.merge()
    Managed --> Removed: em.remove()
    Removed --> [*]
    
    note right of Transient
        No asociada a EM
        No en BD
    end note
    
    note right of Managed
        Asociada a EM
        Cambios tracked
        Sincronizado con BD
    end note
    
    note right of Detached
        EM cerrado
        Cambios no tracked
        Pero aún válida
    end note
    
    note right of Removed
        Marcada para delete
        em.flush() → DELETE SQL
    end note
```

---

## 🎓 Patrones de Diseño Utilizados

```mermaid
graph TB
    subgraph Patrones["Patrones de Diseño"]
        MVC["🔷 MVC Pattern<br/>Model-View-Controller"]
        DAO["🔶 DAO Pattern<br/>Data Access Object"]
        TM["🟨 Template Method<br/>GenericDAO"]
        SINGLETON["🟩 Singleton<br/>JpaUtil"]
        FACADE["🔵 Facade<br/>Service Layer"]
    end
    
    IMPL["Implementación en GestionInventarios"]
    
    MVC -->|Controllers, Services, Entities| IMPL
    DAO -->|GenericDAO, SpecificDAOs| IMPL
    TM -->|GenericDAO<T,ID>| IMPL
    SINGLETON -->|JpaUtil EntityManagerFactory| IMPL
    FACADE -->|Services wrapping DAOs| IMPL
```

---

## 📊 Tabla Comparativa: Capas

| Capa | Clase | Responsabilidad | Ejemplo |
|------|-------|-----------------|---------|
| **REST** | Controller | HTTP endpoints | `ProductoController` |
| **Lógica** | Service | Validaciones | `ProductoService` |
| **Datos** | DAO | Persistencia | `ProductoDAO` |
| **Modelo** | Entity | Mapeo OR | `Producto.java` |
| **Util** | JpaUtil | EntityManager | `JpaUtil` |

---

## 🔌 Configuración de Conexión

```mermaid
graph LR
    APP["Application<br/>GestionInventarios"]
    
    PX["persistence.xml<br/>Unidad Persistencia"]
    
    JDBC["JDBC Driver<br/>com.mysql.cj.jdbc.Driver"]
    
    URL["URL<br/>jdbc:mysql://localhost:3306<br/>/gestioninventario"]
    
    CREDS["Credenciales<br/>user: root<br/>password: (empty)"]
    
    MYSQL["MySQL Server<br/>Puerto 3306"]
    
    APP --> PX
    PX --> JDBC
    PX --> URL
    PX --> CREDS
    JDBC --> MYSQL
    URL --> MYSQL
    CREDS --> MYSQL
```

---

Generados: Abril 2026
