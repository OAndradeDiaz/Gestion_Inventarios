# ARQUITECTURA DEL PROYECTO

## Sistema de Gestión de Inventarios

---

## 📐 ARQUITECTURA GENERAL

```
┌─────────────────────────────────────────────────────────────┐
│                      CAPA PRESENTACIÓN                       │
│  (HTML5, CSS3, JavaScript - Navegador Web)                  │
│  • index.html (Login)                                        │
│  • dashboard.html (UI Principal)                             │
│  • css/styles.css (Estilos)                                  │
│  • js/api.js (Consumo de API)                               │
│  • js/app.js (Lógica de interfaz)                           │
└────────────────┬────────────────────────────────────────────┘
                 │ HTTP/REST (JSON)
┌────────────────▼────────────────────────────────────────────┐
│               CAPA DE PRESENTACIÓN (SERVER)                  │
│                    Controllers REST                           │
│  • ProveedorController                                       │
│  • ProductoController                                        │
│  • ClienteController                                         │
│  • PedidoController                                          │
│  • DetallePedidoController                                   │
│  • HistorialEntregaController                                │
└────────────────┬────────────────────────────────────────────┘
                 │
┌────────────────▼────────────────────────────────────────────┐
│                  CAPA DE LÓGICA DE NEGOCIO                   │
│                        Services                              │
│  • ProveedorService       • DetallePedidoService             │
│  • ProductoService        • HistorialEntregaService          │
│  • ClienteService         • PedidoService                    │
│                                                              │
│  Responsabilidades:                                          │
│  ✓ Validación de datos                                       │
│  ✓ Cálculos y transformaciones                               │
│  ✓ Actualizaciones automáticas (stock)                       │
│  ✓ Reglas de negocio                                         │
└────────────────┬────────────────────────────────────────────┘
                 │
┌────────────────▼────────────────────────────────────────────┐
│                      CAPA DE DATOS (DAOs)                    │
│                    Data Access Objects                       │
│  • GenericDAO (Clase base)                                   │
│  • ProveedorDAO                                              │
│  • ProductoDAO (con métodos especializados)                  │
│  • ClienteDAO                                                │
│  • PedidoDAO (con métodos especializados)                    │
│  • DetallePedidoDAO                                          │
│  • HistorialEntregaDAO                                       │
└────────────────┬────────────────────────────────────────────┘
                 │ JPA/Hibernate
┌────────────────▼────────────────────────────────────────────┐
│              CAPA DE PERSISTENCIA (ORM)                      │
│                    Jakarta Persistence                       │
│             Entidades (Entity Classes)                       │
│  • Proveedor         • Pedido                                │
│  • Producto          • DetallePedido                         │
│  • Cliente           • HistorialEntrega                      │
│                                                              │
│  (Mapeo Object-Relational automático)                        │
└────────────────┬────────────────────────────────────────────┘
                 │ SQL
┌────────────────▼────────────────────────────────────────────┐
│                   CAPA DE BASE DE DATOS                      │
│                       MySQL 8.0                              │
│                                                              │
│  Tablas:                                                     │
│  ✓ proveedores                                               │
│  ✓ productos                                                 │
│  ✓ clientes                                                  │
│  ✓ pedidos                                                   │
│  ✓ detalles_pedido                                           │
│  ✓ historial_entregas                                        │
└──────────────────────────────────────────────────────────────┘
```

---

## 📦 PATRONES DE DISEÑO UTILIZADOS

### 1. **DAO (Data Access Object)**
- Cada entidad tiene su DAO
- Encapsula la lógica de acceso a datos
- Facilita cambios en la BD sin afectar el resto del código

```java
public class ProductoDAO extends GenericDAO<Producto, Long> {
    // Métodos especializados
    public List<Producto> findByProveedor(Long idProveedor) { ... }
    public List<Producto> findLowStock(Integer minStock) { ... }
}
```

### 2. **Service Layer**
- Contiene la lógica de negocio
- Valida datos antes de guardar
- Coordina múltiples DAOs

```java
public class ProductoService {
    private final ProductoDAO dao = new ProductoDAO();
    
    public Producto crearProducto(...) {
        // Validaciones
        // Cálculos
        // Guardar
    }
}
```

### 3. **Repository Pattern (GenericDAO)**
- Clase base genérica para operaciones CRUD comunes
- Evita duplicación de código
- Métodos: create(), findById(), findAll(), update(), delete()

### 4. **REST (Representational State Transfer)**
- Endpoints siguiendo convenciones REST
- Métodos HTTP: GET, POST, PUT, DELETE
- Formato JSON para solicitudes y respuestas

### 5. **MVC (Model-View-Controller)**
- **Model:** Entidades (Producto, Cliente, etc.)
- **View:** HTML + CSS + JavaScript
- **Controller:** REST Controllers

---

## 🔄 FLUJO DE UNA SOLICITUD

### Ejemplo: Crear un nuevo producto

```
1. USUARIO (Frontend)
   └─ Rellena formulario y hace click en "Guardar"

2. JAVASCRIPT (api.js)
   └─ fetch POST a /api/productos con datos JSON

3. TOMCAT RECIBE
   └─ HTTP POST /api/productos

4. JERSEY (JAX-RS)
   └─ Enruta a ProductoController.crear()

5. CONTROLLER (ProductoController)
   └─ Recibe JSON
   └─ Llama a ProductoService.crearProducto()

6. SERVICE (ProductoService)
   └─ Valida datos (nombre, precio, stock, etc.)
   └─ Si hay error, lanza excepción
   └─ Si es válido, llama a ProductoDAO.create()

7. DAO (ProductoDAO)
   └─ Llama a JPA (Hibernate)

8. JPA/HIBERNATE
   └─ Convierte objeto en SQL
   └─ Ejecuta INSERT en la BD

9. MYSQL
   └─ Inserta registro en tabla "productos"
   └─ Retorna ID generado

10. DE VUELTA (Response Chain)
    └─ DAO retorna Producto creado
    └─ Service retorna Producto
    └─ Controller convierte a JSON
    └─ HTTP 201 Created con JSON del producto

11. JAVASCRIPT RECIBE
    └─ Parsea JSON
    └─ Actualiza la tabla en pantalla
    └─ Muestra mensaje de éxito

12. USUARIO VE
    └─ Producto nuevo en la tabla
```

---

## 🔒 ACTUALIZACIÓN AUTOMÁTICA DE STOCK

### Flujo especial en DetallePedidoService

```
Usuario crea detalle de pedido
    ↓
DetallePedidoService.crearDetalle() valida:
    ├─ ¿Existe el producto? → Sino, error
    ├─ ¿Existe el pedido? → Sino, error
    └─ ¿Hay stock suficiente? → Sino, error
    ↓
Si todo es válido:
    ├─ Crea el DetallePedido
    ├─ Guarda en la BD
    └─ ProductoService.disminuirStock() ← AUTOMÁTICO
    ↓
ProductoDAO.decreaseStock():
    ├─ Obtiene producto
    ├─ Resta cantidad del stock actual
    └─ Actualiza en la BD
    ↓
El stock aparece actualizado en la tabla de productos
```

---

## 📡 ENDPOINTS PRINCIPALES

### Patrón de Ruta
```
/api/{recurso}              → Obtener todos
/api/{recurso}/{id}         → Obtener por ID
/api/{recurso}              → POST crear
/api/{recurso}/{id}         → PUT actualizar
/api/{recurso}/{id}         → DELETE eliminar
/api/{recurso}/{criterio}   → GET filtrado
```

### Ejemplo: Productos
```
GET    /api/productos                      → Todos
GET    /api/productos/5                    → Por ID
GET    /api/productos/proveedor/3          → Por proveedor
GET    /api/productos/bajo-stock/10        → Con bajo stock
POST   /api/productos                      → Crear
PUT    /api/productos/5                    → Actualizar
DELETE /api/productos/5                    → Eliminar
```

---

## 🗄️ MODELO ENTIDAD-RELACIÓN

```sql
proveedores ◄──┐
                │ id_proveedor (FK)
             productos
                │
                │ (sin relación directa)
                
clientes ◄──────┐
                 │ id_cliente (FK)
              pedidos
                 │
                 ├─→ detalles_pedido ◄─────┐
                 │   id_pedido (FK)        │
                 │                    productos
                 │   id_producto (FK) (FK)
                 │
                 └─→ historial_entregas
                     id_pedido (FK)
```

---

## 💾 GESTIÓN DE TRANSACCIONES

Cada operación en el DAO usa transacciones:

```java
public T create(T entity) {
    EntityManager em = JpaUtil.getEntityManager();
    try {
        em.getTransaction().begin();        // Inicia transacción
        em.persist(entity);                 // Persiste objeto
        em.getTransaction().commit();       // Confirma cambios
        return entity;
    } catch (Exception ex) {
        if (em.getTransaction().isActive()) {
            em.getTransaction().rollback(); // Deshace cambios
        }
        throw new RuntimeException(...);
    } finally {
        em.close();                         // Cierra conexión
    }
}
```

---

## 🔌 CONFIGURACIÓN DE PERSISTENCIA

### persistence.xml
```xml
<persistence-unit name="gestioninventarioPU">
    <provider>org.hibernate.jpa.HibernateJpaProvider</provider>
    
    <class>...Proveedor</class>    <!-- Mapeo de entidades -->
    <class>...Producto</class>
    <class>...Cliente</class>
    <class>...Pedido</class>
    <class>...DetallePedido</class>
    <class>...HistorialEntrega</class>
    
    <properties>
        <property name="hibernate.dialect" 
                  value="org.hibernate.dialect.MySQL8Dialect"/>
        <property name="hibernate.hbm2ddl.auto" value="update"/>
        <property name="hibernate.show_sql" value="false"/>
    </properties>
</persistence-unit>
```

---

## 🎨 ESTRUCTURA DEL FRONTEND

```
┌─────────────────────────────────────┐
│         Navegador Web              │
│                                   │
│  index.html (Login)               │
│      ↓                            │
│  dashboard.html                   │
│  ├─ Navbar (arriba)               │
│  ├─ Sidebar (menu lateral)        │
│  └─ Main Content                  │
│      ├─ Section Dashboard         │
│      ├─ Section Proveedores       │
│      ├─ Section Productos         │
│      ├─ Section Clientes          │
│      ├─ Section Pedidos           │
│      └─ Section Entregas          │
│                                   │
│  Modal para formularios            │
└─────────────────────────────────────┘
        ↑
    api.js (Fetch API)
        ↑
    /api/... (REST Endpoints)
```

---

## 📊 DIAGRAMA DE COMPONENTES

```
┌──────────────────────────────────────────────────────────────┐
│                      APLICACIÓN WEB                          │
├──────────────────────────────────────────────────────────────┤
│                                                              │
│  ┌─────────────────────────────────────────────────────┐   │
│  │        JAKARTA REST FRAMEWORK (Jersey)              │   │
│  │                                                    │   │
│  │  Controllers → Services → DAOs → JPA → MySQL      │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                              │
│  ┌─────────────────────────────────────────────────────┐   │
│  │            JAKARTA PERSISTENCE (Hibernate)         │   │
│  │                                                    │   │
│  │  Mapeo automático de Entidades a Tablas           │   │
│  │  Gestión de transacciones                         │   │
│  │  Connection pooling                               │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                              │
└──────────────────────────────────────────────────────────────┘
```

---

## 🚀 FLUJO DE DESPLIEGUE

```
Código Fuente (.java)
    ↓
Compilación (Maven)
    ↓
Empaquetamiento (.war)
    ↓
Despliegue en Tomcat
    ↓
Aplicación corriendo en http://localhost:8080/GestionInventarios/
```

---

## 📝 NOTAS IMPORTANTES

1. **Seguridad:** Validar siempre en backend
2. **Transacciones:** Garantizan consistencia de datos
3. **Stock:** Se actualiza automáticamente
4. **Errores:** Se manejan en todos los niveles
5. **JSON:** Formato estándar para comunicación cliente-servidor

---

**Última actualización:** Abril 2024  
**Versión:** 1.0
