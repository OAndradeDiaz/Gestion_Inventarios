# Sistema de Gestión de Inventarios para Emprendimientos Locales

## 📋 Descripción del Proyecto

Este es un **sistema web completo** para que pequeños emprendimientos locales gestionen su inventario de productos, proveedores, clientes y pedidos. El sistema reemplaza las hojas de cálculo con una solución profesional que permite:

- ✅ Registrar productos con información detallada
- ✅ Administrar proveedores de los productos
- ✅ Gestionar clientes y sus pedidos
- ✅ Llevar control del inventario en tiempo real
- ✅ Registrar entregas de pedidos con historial
- ✅ Actualización automática de stock al crear pedidos

## 🏗️ Arquitectura del Proyecto

```
GestionInventarios/
├── src/
│   ├── main/
│   │   ├── java/com/mycompany/gestioninventario/
│   │   │   ├── model/entity/          # Entidades JPA
│   │   │   ├── DAO/                   # Acceso a datos
│   │   │   ├── service/               # Lógica de negocio
│   │   │   ├── controller/            # Recursos REST
│   │   │   ├── util/                  # Utilidades
│   │   │   └── JakartaRestConfiguration.java
│   │   ├── webapp/
│   │   │   ├── index.html             # Página de login
│   │   │   ├── dashboard.html         # Panel principal
│   │   │   ├── css/styles.css         # Estilos
│   │   │   ├── js/api.js              # Funciones de API
│   │   │   └── js/app.js              # Lógica de la app
│   │   └── resources/META-INF/persistence.xml
│   └── test/java/
├── pom.xml                             # Dependencias Maven
├── database_setup.sql                  # Script de BD
└── README.md                           # Este archivo
```

## 🗄️ Estructura de la Base de Datos

El sistema utiliza **6 tablas** en MySQL:

### 1. **proveedores**
- `id_proveedor` (PK)
- `nombre`
- `contacto`
- `telefono`
- `email`

### 2. **productos**
- `id_producto` (PK)
- `nombre`
- `descripcion`
- `precio`
- `stock`
- `id_proveedor` (FK)

### 3. **clientes**
- `id_cliente` (PK)
- `nombre`
- `direccion`
- `telefono`
- `email`

### 4. **pedidos**
- `id_pedido` (PK)
- `id_cliente` (FK)
- `fecha_pedido`
- `estado` (pendiente, en proceso, entregado)

### 5. **detalles_pedido**
- `id_detalle` (PK)
- `id_pedido` (FK)
- `id_producto` (FK)
- `cantidad`
- `precio_unitario`

### 6. **historial_entregas**
- `id_entrega` (PK)
- `id_pedido` (FK)
- `fecha_entrega`
- `estado_entrega`
- `observaciones`

## 📋 Requisitos

### Backend
- **Java 21+** (LTS)
- **Maven 3.6+**
- **Tomcat 10+** como servidor de aplicaciones
- **MySQL 8.0+**

### Tecnologías Utilizadas
- **Jakarta EE 10** (Antes Java EE)
- **Hibernate 6.2** (JPA Implementation)
- **Jersey 3.1** (JAX-RS Implementation)
- **MySQL Connector 8.0**

## 🚀 Instalación y Configuración

### Paso 1: Crear la Base de Datos

1. Abre **MySQL Workbench** o la línea de comandos de MySQL
2. Ejecuta el script `database_setup.sql`:

```bash
mysql -u root -p < database_setup.sql
```

O si tienes contraseña en MySQL:

```bash
mysql -u root -p12345 < database_setup.sql
```

3. Verifica que la base de datos se creó correctamente:

```sql
USE gestion_inventarios;
SHOW TABLES;
```

### Paso 2: Configurar la Conexión a Base de Datos

Abre el archivo `src/main/resources/META-INF/persistence.xml` y actualiza los datos de conexión:

```xml
<property name="jakarta.persistence.jdbc.url" value="jdbc:mysql://localhost:3306/gestion_inventarios"/>
<property name="jakarta.persistence.jdbc.user" value="root"/>
<property name="jakarta.persistence.jdbc.password" value=""/>  <!-- Tu contraseña -->
```

### Paso 3: Compilar el Proyecto

En la terminal, dentro de la carpeta del proyecto:

```bash
mvn clean install
```

### Paso 4: Desplegar en Tomcat

1. Abre **NetBeans**
2. Abre el proyecto: File → Open Project → Selecciona la carpeta GestionInventarios
3. Presiona **F6** o haz clic en "Run Project"
4. NetBeans compilará y desplegará automáticamente en Tomcat

### Paso 5: Acceder a la Aplicación

Abre tu navegador y ve a:

```
http://localhost:8080/GestionInventarios/
```

### Credenciales de Acceso Demo

- **Usuario:** `admin`
- **Contraseña:** `123456`

## 📡 Endpoints REST de la API

### Proveedores
- `GET /api/proveedores` - Obtener todos
- `GET /api/proveedores/{id}` - Obtener por ID
- `POST /api/proveedores` - Crear nuevo
- `PUT /api/proveedores/{id}` - Actualizar
- `DELETE /api/proveedores/{id}` - Eliminar

### Productos
- `GET /api/productos` - Obtener todos
- `GET /api/productos/{id}` - Obtener por ID
- `GET /api/productos/proveedor/{idProveedor}` - Obtener por proveedor
- `GET /api/productos/bajo-stock/{minStock}` - Obtener con bajo stock
- `POST /api/productos` - Crear nuevo
- `PUT /api/productos/{id}` - Actualizar
- `DELETE /api/productos/{id}` - Eliminar

### Clientes
- `GET /api/clientes` - Obtener todos
- `GET /api/clientes/{id}` - Obtener por ID
- `POST /api/clientes` - Crear nuevo
- `PUT /api/clientes/{id}` - Actualizar
- `DELETE /api/clientes/{id}` - Eliminar

### Pedidos
- `GET /api/pedidos` - Obtener todos
- `GET /api/pedidos/{id}` - Obtener por ID
- `GET /api/pedidos/cliente/{idCliente}` - Obtener por cliente
- `GET /api/pedidos/estado/{estado}` - Obtener por estado
- `GET /api/pedidos/pendientes` - Obtener pendientes
- `POST /api/pedidos` - Crear nuevo
- `PUT /api/pedidos/{id}/estado/{estado}` - Actualizar estado
- `DELETE /api/pedidos/{id}` - Eliminar

### Detalles de Pedido
- `GET /api/detalles-pedido` - Obtener todos
- `GET /api/detalles-pedido/pedido/{idPedido}` - Obtener detalles de un pedido
- `GET /api/detalles-pedido/producto/{idProducto}` - Obtener por producto
- `GET /api/detalles-pedido/total-pedido/{idPedido}` - Calcular total del pedido
- `POST /api/detalles-pedido` - Crear nuevo (actualiza stock automáticamente)
- `PUT /api/detalles-pedido/{id}` - Actualizar
- `DELETE /api/detalles-pedido/{id}` - Eliminar (restaura stock)

### Historial de Entregas
- `GET /api/historial-entregas` - Obtener todos
- `GET /api/historial-entregas/{id}` - Obtener por ID
- `GET /api/historial-entregas/pedido/{idPedido}` - Obtener entregas de un pedido
- `GET /api/historial-entregas/cliente/{idCliente}` - Obtener entregas de un cliente
- `GET /api/historial-entregas/estado/{estado}` - Obtener por estado
- `POST /api/historial-entregas` - Registrar nueva entrega
- `PUT /api/historial-entregas/{id}` - Actualizar
- `DELETE /api/historial-entregas/{id}` - Eliminar

## 🎯 Características Principales

### ✨ Gestión Automática de Stock
Al crear un detalle de pedido, el sistema:
1. Valida que haya stock disponible
2. Disminuye automáticamente el stock
3. Restaura el stock si se elimina el detalle

### 📊 Dashboard
Muestra estadísticas en tiempo real:
- Total de productos
- Total de pedidos
- Total de clientes
- Total de proveedores

### 🔒 Seguridad
- Validación de datos en cliente y servidor
- Manejo de errores robusto
- Gestión de excepciones

### 📱 Interfaz Responsive
- Diseño adaptable a dispositivos móviles
- Navegación intuitiva
- Tablas organizadas

## 🧪 Casos de Uso del Sistema

### Caso 1: Crear un Pedido con Múltiples Productos

1. Ir a la sección **Pedidos**
2. Hacer clic en **+ Nuevo Pedido**
3. Seleccionar un cliente
4. Guardar el pedido
5. Hacer clic en **+ Producto** para agregar productos
6. Seleccionar producto y cantidad
7. El stock se actualiza automáticamente

### Caso 2: Consultar Historial de Entregas por Cliente

1. Ir a la sección **Entregas**
2. Se mostrarán todos los historiales de entrega
3. Filtrar por cliente usando el ID del cliente

### Caso 3: Gestionar Inventario

1. Ir a la sección **Productos**
2. Ver todos los productos con su stock actual
3. Editar producto para actualizar información
4. Eliminar productos que ya no se venden

## 📝 Flujo del Sistema

```
1. REGISTRAR PROVEEDORES
   ↓
2. REGISTRAR PRODUCTOS (asignar proveedor)
   ↓
3. REGISTRAR CLIENTES
   ↓
4. CREAR PEDIDOS
   ↓
5. AGREGAR PRODUCTOS AL PEDIDO (stock disminuye)
   ↓
6. ACTUALIZAR ESTADO DEL PEDIDO
   ↓
7. REGISTRAR ENTREGA
   ↓
8. CONSULTAR HISTORIAL
```

## 🐛 Solución de Problemas

### Error: "Connection refused" al conectar con MySQL
- Verifica que MySQL esté corriendo
- Revisa el puerto (por defecto 3306)
- Actualiza las credenciales en `persistence.xml`

### Error: "404 Not Found" al acceder a la aplicación
- Verifica que Tomcat esté corriendo
- Asegúrate de que el proyecto está desplegado
- Usa la URL correcta: `http://localhost:8080/GestionInventarios/`

### Error: "No results were returned by the query"
- Verifica que la base de datos está creada
- Ejecuta nuevamente el script `database_setup.sql`

## 👨‍💼 Estructura del Equipo (Máximo 2 Estudiantes)

Se recomienda dividir las tareas:

**Estudiante 1:**
- Backend (Entidades, DAOs, Services, Controllers)
- Configuración de Tomcat y MySQL

**Estudiante 2:**
- Frontend (HTML, CSS, JavaScript)
- Documentación y video

## 📹 Video de Demostración

El proyecto debe incluir un video en YouTube donde se explique:
1. Cómo ejecutar el sistema
2. Demostración de creación de proveedores y productos
3. Creación de un pedido con múltiples productos
4. Consulta del historial de entregas
5. Demostración del stock actualizándose automáticamente

**Importante:** Incluir el enlace al video en la documentación final.

## ✅ Requisitos Mínimos Cumplidos

- ✅ **CRUD completo** para Productos, Proveedores y Clientes
- ✅ **Endpoint REST** para crear pedidos con múltiples productos
- ✅ **Actualización automática** de stock
- ✅ **Endpoint REST** para consultar historial de entregas por cliente
- ✅ **Frontend en JavaScript** consumiendo endpoints (Fetch API)
- ✅ **Persistencia en MySQL** usando JPA
- ✅ **Desplegable en Tomcat** sin errores
- ✅ **6 tablas** en la base de datos
- ✅ **Instrucciones de instalación** claras

## 📚 Tecnologías Principales

| Componente | Tecnología | Versión |
|-----------|-----------|---------|
| Lenguaje | Java | 21+ |
| Framework Web | Jakarta EE | 10.0 |
| ORM | Hibernate | 6.2 |
| REST API | Jersey | 3.1 |
| Base de Datos | MySQL | 8.0+ |
| Servidor | Tomcat | 10+ |
| Frontend | HTML5/CSS3/JavaScript | ES6+ |

## 📞 Soporte

Para cualquier duda o problema:
1. Revisa la sección de "Solución de Problemas"
2. Consulta los logs de Tomcat
3. Verifica la consola del navegador (F12)

## 📄 Licencia

Este proyecto es de código educativo para la Fundación Universitaria Compensar.

---

**Última actualización:** Abril 2024  
**Versión:** 1.0 (Inicial)  
**Estado:** ✅ Completo y Funcional
