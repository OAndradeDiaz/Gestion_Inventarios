# Arquitectura Backend - Sistema de Gestión de Inventarios

## 📋 Resumen Ejecutivo

Este proyecto implementa una **arquitectura de 3 capas (MVC-DAO)** con separación clara de responsabilidades, utilizando **Jakarta EE 10** y **Hibernate JPA** para una aplicación web de gestión de inventarios.

**Stack Tecnológico:**
- **Framework**: Jakarta EE 10
- **API REST**: Jakarta REST (JAX-RS) con Jersey 3.1.1
- **ORM**: Hibernate JPA 3.0
- **Base de Datos**: MySQL
- **Java Version**: 21+
- **Build Tool**: Maven
- **Servidor**: Tomcat (empaquetado como WAR)

---

## 🏗️ Estructura de Capas

```
┌─────────────────────────────────────────────────────────┐
│         CAPA DE PRESENTACIÓN (Controllers REST)         │
│  @Path, @GET, @POST, @PUT, @DELETE - Jakarta REST      │
└─────────────────────────┬───────────────────────────────┘
                          │
┌─────────────────────────▼───────────────────────────────┐
│       CAPA DE LÓGICA DE NEGOCIO (Services)              │
│   Validaciones, Orquestación, Reglas de Negocio        │
└─────────────────────────┬───────────────────────────────┘
                          │
┌─────────────────────────▼───────────────────────────────┐
│       CAPA DE ACCESO A DATOS (DAOs)                     │
│   Patrón DAO Genérico + DAOs Específicos                │
└─────────────────────────┬───────────────────────────────┘
                          │
┌─────────────────────────▼───────────────────────────────┐
│   CAPA DE MODELOS (JPA Entities)                        │
│   Mapeo Objeto-Relacional con Hibernate                 │
└─────────────────────────┬───────────────────────────────┘
                          │
┌─────────────────────────▼───────────────────────────────┐
│     CAPA DE PERSISTENCIA (Base de Datos)                │
│            MySQL con JPA/Hibernate                      │
└─────────────────────────────────────────────────────────┘
```

---

## 📂 Estructura de Directorios

```
src/main/java/com/mycompany/gestioninventario/
├── controller/              # REST Controllers (endpoints)
│   ├── ClienteController.java
│   ├── ProductoController.java
│   ├── ProveedorController.java
│   ├── PedidoController.java
│   ├── DetallePedidoController.java
│   └── HistorialEntregaController.java
│
├── service/                 # Servicios (lógica de negocio)
│   ├── ClienteService.java
│   ├── ProductoService.java
│   ├── ProveedorService.java
│   ├── PedidoService.java
│   ├── DetallePedidoService.java
│   └── HistorialEntregaService.java
│
├── DAO/                     # Data Access Objects
│   ├── GenericDAO.java      # DAO Genérico (plantilla)
│   ├── ClienteDAO.java
│   ├── ProductoDAO.java
│   ├── ProveedorDAO.java
│   ├── PedidoDAO.java
│   ├── DetallePedidoDAO.java
│   └── HistorialEntregaDAO.java
│
├── model/entity/            # Entidades JPA
│   ├── Cliente.java
│   ├── Producto.java
│   ├── Proveedor.java
│   ├── Pedido.java
│   ├── DetallePedido.java
│   └── HistorialEntrega.java
│
├── util/                    # Utilidades
│   └── JpaUtil.java         # Gestor de EntityManager
│
└── JakartaRestConfiguration.java  # Configuración REST
```

---

## 🔧 Componentes Principales

### 1. **CAPA DE PRESENTACIÓN - Controllers**

**Responsabilidad:** Exponer endpoints REST y manejar las peticiones HTTP.

**Características:**
- Anotaciones de Jakarta REST: `@Path`, `@GET`, `@POST`, `@PUT`, `@DELETE`
- Manejo de parámetros: `@PathParam`, `@QueryParam`, `@RequestBody`
- Respuestas: `Response` con códigos HTTP adecuados
- Serialización automática a JSON

**Ejemplo de estructura:**

```java
@Path("/productos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductoController {
    
    private final ProductoService service = new ProductoService();
    
    @GET
    public Response obtenerTodos() { }
    
    @GET
    @Path("{id}")
    public Response obtenerPorId(@PathParam("id") Long id) { }
    
    @POST
    public Response crear(Producto producto) { }
    
    @PUT
    @Path("{id}")
    public Response actualizar(@PathParam("id") Long id, Producto producto) { }
    
    @DELETE
    @Path("{id}")
    public Response eliminar(@PathParam("id") Long id) { }
}
```

**Endpoints Disponibles:**

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/productos` | Obtener todos los productos |
| GET | `/productos/{id}` | Obtener producto por ID |
| GET | `/productos/proveedor/{idProveedor}` | Productos por proveedor |
| GET | `/productos/bajo-stock/{minStock}` | Productos con bajo stock |
| POST | `/productos` | Crear nuevo producto |
| PUT | `/productos/{id}` | Actualizar producto |
| DELETE | `/productos/{id}` | Eliminar producto |

(Similar para Clientes, Proveedores, Pedidos, etc.)

---

### 2. **CAPA DE LÓGICA DE NEGOCIO - Services**

**Responsabilidad:** Implementar reglas de negocio, validaciones y orquestación de operaciones.

**Características:**
- Validación de datos de entrada
- Lógica empresarial
- Manejo de excepciones
- Uso de múltiples DAOs para operaciones complejas

**Ejemplo de estructura:**

```java
public class ProductoService {
    
    private final ProductoDAO dao = new ProductoDAO();
    private final ProveedorDAO proveedorDAO = new ProveedorDAO();
    
    public Producto crearProducto(String nombre, String descripcion, 
                                  BigDecimal precio, Integer stock, 
                                  Long idProveedor) {
        // Validaciones
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        if (precio.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El precio debe ser > 0");
        }
        
        // Verificar que el proveedor existe
        Proveedor proveedor = proveedorDAO.findById(idProveedor);
        if (proveedor == null) {
            throw new IllegalArgumentException("Proveedor no encontrado");
        }
        
        // Crear entidad y persistir
        Producto producto = new Producto(nombre, descripcion, precio, 
                                         stock, proveedor);
        return dao.create(producto);
    }
    
    // Más métodos de negocio...
}
```

**Patrones Implementados:**
- ✅ Validación de entrada
- ✅ Verificación de integridad referencial
- ✅ Manejo de excepciones personalizadas
- ✅ Operaciones complejas con múltiples entidades

---

### 3. **CAPA DE ACCESO A DATOS - DAOs**

**Responsabilidad:** Encapsular las operaciones de persistencia contra la base de datos.

#### 3.1 **GenericDAO - Template Method Pattern**

Base abstracta reutilizable para todas las entidades:

```java
public abstract class GenericDAO<T, ID> {
    
    private final Class<T> entityClass;
    
    public GenericDAO(Class<T> entityClass) {
        this.entityClass = entityClass;
    }
    
    // Operaciones CRUD genéricas
    public T create(T entity) { }
    public T findById(ID id) { }
    public List<T> findAll() { }
    public T update(T entity) { }
    public void delete(ID id) { }
}
```

**Operaciones CRUD Genéricas:**

| Operación | Método | Descripción |
|-----------|--------|-------------|
| Create | `create(T entity)` | Insertar nueva entidad |
| Read | `findById(ID id)` | Obtener por clave primaria |
| Read | `findAll()` | Obtener todas las entidades |
| Update | `update(T entity)` | Actualizar entidad existente |
| Delete | `delete(ID id)` | Eliminar entidad por ID |

**Características de GenericDAO:**
- Manejo automático de transacciones
- Rollback en caso de error
- Liberación de recursos (EntityManager)
- Manejo de excepciones

#### 3.2 **DAOs Específicos**

Extienden `GenericDAO` con consultas y operaciones especializadas:

```java
public class ProductoDAO extends GenericDAO<Producto, Long> {
    
    public ProductoDAO() {
        super(Producto.class);
    }
    
    // Consultas específicas
    public List<Producto> findByProveedor(Long idProveedor) { }
    public List<Producto> findLowStock(Integer minStock) { }
    public void updateStock(Long idProducto, Integer nuevoStock) { }
    public void decreaseStock(Long idProducto, Integer cantidad) { }
}
```

**Ventajas:**
- Reutilización de código CRUD
- Consultas personalizadas por entidad
- Lógica especializada en persistencia

---

### 4. **CAPA DE MODELOS - JPA Entities**

**Responsabilidad:** Representar las tablas de base de datos como clases Java.

**Anotaciones JPA Utilizadas:**

```java
@Entity                          // Marca la clase como entidad JPA
@Table(name = "productos")       // Nombre de la tabla
public class Producto implements Serializable {
    
    @Id                          // Clave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // Auto-increment
    @Column(name = "id_producto")
    private Long idProducto;
    
    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;
    
    @Column(name = "precio", nullable = false)
    private BigDecimal precio;
    
    @ManyToOne(fetch = FetchType.EAGER)  // Relación Many-to-One
    @JoinColumn(name = "id_proveedor", nullable = false)
    private Proveedor proveedor;
    
    // Getters, setters y constructores...
}
```

**Anotaciones JPA Principales:**

| Anotación | Propósito |
|-----------|-----------|
| `@Entity` | Marca clase como entidad persistente |
| `@Table` | Define nombre de tabla |
| `@Id` | Clave primaria |
| `@GeneratedValue` | Estrategia de generación de ID |
| `@Column` | Define columna con restricciones |
| `@ManyToOne` | Relación muchos a uno |
| `@OneToMany` | Relación uno a muchos |
| `@JoinColumn` | Define columna de relación |
| `@Transient` | Campo no persistente |

**Entidades del Proyecto:**

1. **Producto** - Artículos del inventario
2. **Proveedor** - Proveedores de productos
3. **Cliente** - Clientes que realizan pedidos
4. **Pedido** - Órdenes de compra/venta
5. **DetallePedido** - Líneas de detalle de pedido
6. **HistorialEntrega** - Registro de entregas

---

### 5. **UTILIDADES - JpaUtil**

**Responsabilidad:** Centralizar la gestión del `EntityManagerFactory` y `EntityManager`.

```java
public class JpaUtil {
    
    private static final String PERSISTENCE_UNIT_NAME = "gestioninventarioPU";
    private static EntityManagerFactory emf;
    
    static {
        try {
            emf = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT_NAME);
        } catch (Throwable ex) {
            System.err.println("Error al crear EntityManagerFactory: " + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }
    
    public static EntityManager getEntityManager() {
        return emf.createEntityManager();
    }
    
    public static void close() {
        if (emf != null) {
            emf.close();
        }
    }
}
```

**Características:**
- Inicialización del `EntityManagerFactory` una sola vez
- Creación bajo demanda de `EntityManager`
- Cierre seguro de recursos
- Patrón Singleton para la factory

---

## 🔗 Flujo de una Solicitud HTTP

```
1. Cliente REST → GET /productos/1
   │
2. ProductoController.obtenerPorId(1)
   │
   ├→ ProductoService.obtenerProducto(1)
   │  │
   │  ├→ ProductoDAO.findById(1)
   │  │  │
   │  │  ├→ JpaUtil.getEntityManager()
   │  │  │
   │  │  ├→ EntityManager.find(Producto.class, 1)
   │  │  │  │
   │  │  │  └→ Query a Base de Datos
   │  │  │
   │  │  └→ Retorna Producto
   │  │
   │  └→ Retorna Producto
   │
3. Response.ok(producto).build()
   │
4. Serialización JSON
   │
5. HTTP 200 + JSON → Cliente
```

---

## 📊 Manejo de Transacciones

Las transacciones se manejan explícitamente en los DAOs:

```java
public T create(T entity) {
    EntityManager em = JpaUtil.getEntityManager();
    try {
        em.getTransaction().begin();      // Inicia transacción
        em.persist(entity);               // Registra entidad
        em.getTransaction().commit();     // Confirma cambios
        return entity;
    } catch (Exception ex) {
        if (em.getTransaction().isActive()) {
            em.getTransaction().rollback(); // Revierte en error
        }
        throw new RuntimeException("Error: " + ex.getMessage(), ex);
    } finally {
        em.close();                       // Libera recursos
    }
}
```

**Características:**
- ✅ ACID (Atomicidad, Consistencia, Aislamiento, Durabilidad)
- ✅ Rollback automático en errores
- ✅ Liberación de recursos garantizada

---

## 🔌 Configuración de Persistencia

**Archivo:** `persistence.xml`

```xml
<persistence-unit name="gestioninventarioPU" transaction-type="RESOURCE_LOCAL">
    <provider>org.hibernate.jpa.HibernateJpaProvider</provider>
    
    <class>com.mycompany.gestioninventario.model.entity.Producto</class>
    <class>com.mycompany.gestioninventario.model.entity.Proveedor</class>
    <!-- ... más entidades ... -->
    
    <properties>
        <property name="jakarta.persistence.jdbc.driver" value="com.mysql.cj.jdbc.Driver"/>
        <property name="jakarta.persistence.jdbc.url" value="jdbc:mysql://localhost:3306/gestioninventario"/>
        <property name="jakarta.persistence.jdbc.user" value="root"/>
        <property name="jakarta.persistence.jdbc.password" value=""/>
        
        <!-- Configuración Hibernate -->
        <property name="hibernate.dialect" value="org.hibernate.dialect.MySQLDialect"/>
        <property name="hibernate.show_sql" value="false"/>
        <property name="hibernate.format_sql" value="true"/>
    </properties>
</persistence-unit>
```

---

## 📦 Dependencias Maven

```xml
<!-- Jakarta EE API -->
<dependency>
    <groupId>jakarta.platform</groupId>
    <artifactId>jakarta.jakartaee-api</artifactId>
    <version>10.0.0</version>
    <scope>provided</scope>
</dependency>

<!-- Jakarta REST -->
<dependency>
    <groupId>jakarta.ws.rs</groupId>
    <artifactId>jakarta.ws.rs-api</artifactId>
    <version>3.1.0</version>
</dependency>

<!-- Jersey -->
<dependency>
    <groupId>org.glassfish.jersey.core</groupId>
    <artifactId>jersey-server</artifactId>
    <version>3.1.1</version>
</dependency>

<!-- Hibernate JPA -->
<dependency>
    <groupId>org.hibernate</groupId>
    <artifactId>hibernate-core</artifactId>
    <version>6.2.0.CR1</version>
</dependency>

<!-- MySQL Driver -->
<dependency>
    <groupId>mysql</groupId>
    <artifactId>mysql-connector-java</artifactId>
    <version>8.0.31</version>
</dependency>
```

---

## ✨ Patrones de Diseño Implementados

| Patrón | Ubicación | Propósito |
|--------|-----------|----------|
| **MVC** | Controller-Service-Model | Separación de responsabilidades |
| **DAO** | Package DAO | Abstracción del acceso a datos |
| **Template Method** | GenericDAO | Reutilización de código CRUD |
| **Singleton** | JpaUtil | Gestión única de EntityManagerFactory |
| **Facade** | Services | Simplificar acceso a lógica compleja |
| **Factory** | JakartaRestConfiguration | Registro de controladores REST |
| **Repository** | DAO classes | Encapsulación de operaciones de persistencia |

---

## 🔐 Seguridad y Mejores Prácticas

### Implementadas:
- ✅ Validación de entrada en Services
- ✅ Manejo de excepciones en todos los niveles
- ✅ Transacciones ACID explícitas
- ✅ Separación clara de capas
- ✅ Cierre seguro de recursos (EntityManager)

### Recomendadas para Producción:
- 🔒 Autenticación/Autorización (JWT, OAuth)
- 🔒 Validación adicional con Bean Validation (@Valid)
- 🔒 Logging estructurado (SLF4J, Log4j2)
- 🔒 API Documentation (Swagger/OpenAPI)
- 🔒 Rate limiting y throttling
- 🔒 HTTPS obligatorio
- 🔒 Sanitización de SQL (actualmente safe con JPQL)
- 🔒 Testing (unitario e integración)

---

## 🚀 Cómo Reutilizar esta Arquitectura

### Paso 1: Crear Entidades JPA

```java
@Entity
@Table(name = "mi_tabla")
public class MiEntidad implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "nombre", nullable = false)
    private String nombre;
    // ... más atributos
}
```

### Paso 2: Crear DAO Específico

```java
public class MiEntidadDAO extends GenericDAO<MiEntidad, Long> {
    public MiEntidadDAO() {
        super(MiEntidad.class);
    }
    
    // Consultas específicas...
}
```

### Paso 3: Crear Service

```java
public class MiEntidadService {
    private final MiEntidadDAO dao = new MiEntidadDAO();
    
    public MiEntidad crear(String nombre) {
        // Validaciones...
        MiEntidad entidad = new MiEntidad(nombre);
        return dao.create(entidad);
    }
}
```

### Paso 4: Crear Controller REST

```java
@Path("/mi-entidad")
@Produces(MediaType.APPLICATION_JSON)
public class MiEntidadController {
    private final MiEntidadService service = new MiEntidadService();
    
    @GET
    public Response obtenerTodos() {
        return Response.ok(service.obtenerTodos()).build();
    }
}
```

### Paso 5: Registrar en JakartaRestConfiguration

```java
resources.add(com.mycompany.nuevoapp.controller.MiEntidadController.class);
```

### Paso 6: Actualizar persistence.xml

```xml
<class>com.mycompany.nuevoapp.model.entity.MiEntidad</class>
```

---

## 📈 Escalabilidad y Mejoras Futuras

### Posibles Mejoras:
1. **Inyección de Dependencias** - Usar CDI para DI automático
2. **Caching** - Implementar caché con Redis/Ehcache
3. **Paginación** - Agregar soporte de paginación en consultas
4. **API GraphQL** - Alternativa a REST
5. **Microservicios** - Dividir por dominio de negocio
6. **Message Queue** - Para operaciones asincrónicas (RabbitMQ, Kafka)
7. **CQRS** - Command Query Responsibility Segregation
8. **Event Sourcing** - Persistencia basada en eventos

---

## 📚 Referencias

- [Jakarta EE Documentation](https://jakarta.ee/)
- [Jakarta REST (JAX-RS)](https://jakarta.ee/specifications/restful-ws/)
- [Hibernate JPA](https://hibernate.org/orm/)
- [DAO Pattern](https://www.oracle.com/java/technologies/dataaccessobject.html)
- [Design Patterns in Java](https://refactoring.guru/design-patterns)

---

**Documento generado:** Abril 2026  
**Versión del Proyecto:** 1.0-SNAPSHOT  
**Java Version:** 21+  
**Jakarta EE:** 10.0.0
