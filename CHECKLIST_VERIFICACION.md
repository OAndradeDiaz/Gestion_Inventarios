# ✅ CHECKLIST DE VERIFICACIÓN - SISTEMA DE GESTIÓN DE INVENTARIOS

**Nombre del Equipo:** ________________  
**Integrantes:** ________________, ________________  
**Fecha de Entrega:** ________________  
**Docente:** ________________  

---

## 📋 REQUISITOS TÉCNICOS

### Backend y Servidor
- [ ] Java 21+ instalado y verificado
- [ ] Maven 3.6+ instalado y verificado
- [ ] Tomcat 10+ instalado y configurado
- [ ] Base de datos MySQL 8.0+ disponible
- [ ] Proyecto compila sin errores: `mvn clean install`
- [ ] Aplicación se despliega sin errores en Tomcat

### Base de Datos
- [ ] Base de datos `gestion_inventarios` creada
- [ ] Tabla `proveedores` existe con 5 campos
- [ ] Tabla `productos` existe con 6 campos
- [ ] Tabla `clientes` existe con 5 campos
- [ ] Tabla `pedidos` existe con 4 campos
- [ ] Tabla `detalles_pedido` existe con 5 campos
- [ ] Tabla `historial_entregas` existe con 5 campos
- [ ] Total de 6 tablas en la BD ✓

### Configuración
- [ ] `persistence.xml` configurado correctamente
- [ ] `web.xml` configurado correctamente
- [ ] `pom.xml` contiene todas las dependencias necesarias
- [ ] Jersey/JAX-RS está configurado
- [ ] JPA/Hibernate está configurado

---

## 🎯 REQUISITOS FUNCIONALES

### CRUD Completo (Mínimo 3 Entidades)
- [ ] **Proveedores:**
  - [ ] Crear proveedor
  - [ ] Leer/Listar proveedores
  - [ ] Actualizar proveedor
  - [ ] Eliminar proveedor

- [ ] **Productos:**
  - [ ] Crear producto (asignar proveedor)
  - [ ] Leer/Listar productos
  - [ ] Actualizar producto
  - [ ] Eliminar producto

- [ ] **Clientes:**
  - [ ] Crear cliente
  - [ ] Leer/Listar clientes
  - [ ] Actualizar cliente
  - [ ] Eliminar cliente

### Funcionalidad Específica de Pedidos
- [ ] Crear pedido (vinculado a cliente)
- [ ] Agregar múltiples productos a un pedido
- [ ] El stock se actualiza automáticamente al crear detalle
- [ ] El stock se restaura al eliminar detalle
- [ ] Consultar estado del pedido
- [ ] Cambiar estado del pedido (pendiente → en proceso → entregado)

### Historial de Entregas
- [ ] Registrar entrega de pedido
- [ ] Consultar historial de entregas por pedido
- [ ] **IMPORTANTE:** Consultar historial de entregas por cliente ✓
- [ ] Ver estado de entrega (entregado, parcial, etc.)

---

## 📡 ENDPOINTS REST (Mínimo 4)

### Endpoints Implementados
- [ ] `GET /api/productos` - Obtener todos los productos
- [ ] `POST /api/productos` - Crear producto
- [ ] `POST /api/detalles-pedido` - Crear detalle (con actualización de stock)
- [ ] `GET /api/historial-entregas/cliente/{idCliente}` - Entregas por cliente

### Endpoints Adicionales
- [ ] `GET /api/proveedores`
- [ ] `GET /api/clientes`
- [ ] `GET /api/pedidos`
- [ ] `GET /api/pedidos/cliente/{idCliente}`
- [ ] `PUT /api/pedidos/{id}/estado/{estado}`

---

## 💻 FRONTEND EN JAVASCRIPT

### Consumo de Endpoints
- [ ] Fetch API implementado en `api.js`
- [ ] Mínimo 2 endpoints consumidos desde JavaScript
- [ ] **Endpoint 1:** Obtener y mostrar productos
- [ ] **Endpoint 2:** Crear pedido y agregar productos
- [ ] Respuestas mostradas en pantalla
- [ ] Manejo de errores en el frontend

### Interfaz de Usuario
- [ ] Página de login (`index.html`)
- [ ] Dashboard principal (`dashboard.html`)
- [ ] Tablas con datos de cada entidad
- [ ] Formularios para crear/editar
- [ ] Botones de acción (Crear, Editar, Eliminar)
- [ ] Estilos CSS aplicados (`styles.css`)
- [ ] Interfaz responsiva (funciona en celular)
- [ ] Modal/Popup para formularios
- [ ] Validación de formularios en cliente

---

## 🔄 ACTUALIZACIÓN AUTOMÁTICA DE STOCK

- [ ] Stock disminuye cuando se crea un detalle de pedido
- [ ] Stock se restaura cuando se elimina un detalle
- [ ] No permite crear detalle si no hay stock suficiente
- [ ] Mensaje de error si stock es insuficiente
- [ ] Stock visible en la tabla de productos

---

## 📚 PERSISTENCIA CON JPA

- [ ] Todas las entidades mapeadas con `@Entity`
- [ ] Relaciones `@ManyToOne` configuradas
- [ ] `@GeneratedValue` para IDs autoincrementales
- [ ] `@Table` especificando nombre de tabla
- [ ] `@Column` con restricciones (nullable, unique, etc.)
- [ ] Transacciones manejadas correctamente
- [ ] Sesiones JPA cerradas después de uso

---

## 📦 DESPLIEGUE EN TOMCAT

- [ ] Proyecto genera archivo `.war`
- [ ] `.war` se despliega sin errores
- [ ] Aplicación accesible en `http://localhost:8080/GestionInventarios/`
- [ ] No hay errores 404 al acceder
- [ ] No hay errores 500 durante operaciones
- [ ] Logs de Tomcat muestran "Successfully deployed"

---

## 📖 DOCUMENTACIÓN

### Documentos Requeridos
- [ ] `README.md` - Descripción general del proyecto
- [ ] `INICIO_RAPIDO.md` - Guía paso a paso de instalación
- [ ] `ARQUITECTURA.md` - Documentación de arquitectura
- [ ] `database_setup.sql` - Script de creación de BD
- [ ] `CHECKLIST_VERIFICACION.md` - Este archivo completado
- [ ] Instrucciones claras de instalación ✓
- [ ] Credenciales de base de datos documentadas ✓

### Contenido de README
- [ ] Descripción del proyecto
- [ ] Requisitos de sistema
- [ ] Pasos de instalación
- [ ] Credenciales demo
- [ ] URLs de acceso
- [ ] Troubleshooting

---

## 🎥 VIDEO DE DEMOSTRACIÓN

- [ ] Video grabado y alojado en YouTube
- [ ] Duración mínima: 5-10 minutos
- [ ] Muestra:
  - [ ] Cómo ejecutar la aplicación
  - [ ] Login exitoso
  - [ ] Crear proveedor
  - [ ] Crear producto (vinculado a proveedor)
  - [ ] Crear cliente
  - [ ] Crear pedido
  - [ ] Agregar múltiples productos al pedido
  - [ ] Stock actualizándose automáticamente
  - [ ] Consultar historial de entregas por cliente
  - [ ] Dashboard mostrando estadísticas

- [ ] **Enlace al video:** ___________________________________________________________

---

## ✨ CARACTERÍSTICAS ADICIONALES (BONUS)

- [ ] Búsqueda/Filtrado de productos
- [ ] Productos con bajo stock (alerta visual)
- [ ] Calcular total de pedido
- [ ] Reportes de vendidos por mes
- [ ] Autenticación más robusta
- [ ] Validación adicional
- [ ] Estilos CSS avanzados
- [ ] Animaciones en UI

**Características adicionales implementadas:** ___________________________________________

---

## 🧪 PRUEBAS REALIZADAS

### Funcionalidad Básica
- [ ] Login funciona correctamente
- [ ] Dashboard muestra estadísticas correctas
- [ ] Crear un proveedor
- [ ] Crear un producto con ese proveedor
- [ ] Crear un cliente
- [ ] Crear un pedido para ese cliente
- [ ] Agregar un producto al pedido
- [ ] Verificar que el stock disminuyó
- [ ] Eliminar el detalle del pedido
- [ ] Verificar que el stock se restauró

### Manejo de Errores
- [ ] Intentar crear producto sin proveedor (error)
- [ ] Intentar crear pedido sin cliente (error)
- [ ] Intentar agregar producto sin stock (error)
- [ ] Intentar agregar cantidad 0 (error)
- [ ] Campos requeridos vacíos (error)

### Rendimiento
- [ ] Carga de tablas rápida (< 2 segundos)
- [ ] Respuesta de creación rápida (< 1 segundo)
- [ ] Sin lag al navegar entre secciones
- [ ] Sin errores de memoria

---

## 📝 NOTAS Y OBSERVACIONES

```
[Espacio para notas del equipo]


```

---

## 👥 DISTRIBUCIÓN DE TRABAJO

**Estudiante 1:** ________________________  
Responsabilidades:  
- [ ] 
- [ ] 
- [ ] 

**Estudiante 2:** ________________________  
Responsabilidades:  
- [ ] 
- [ ] 
- [ ] 

---

## 📅 CRONOGRAMA

| Actividad | Inicio | Fin | % Completado |
|-----------|--------|-----|--------------|
| Diseño de BD | | | |
| Crear entidades | | | |
| Crear DAOs | | | |
| Crear Services | | | |
| Crear Controllers | | | |
| Frontend HTML | | | |
| Frontend CSS | | | |
| Frontend JavaScript | | | |
| Testing | | | |
| Documentación | | | |
| Video | | | |
| **TOTAL** | | | |

---

## ✅ VERIFICACIÓN FINAL

**Realizado por:** _________________________ Fecha: __________

Antes de entregar, verifica:

- [ ] Proyecto compila sin errores
- [ ] Base de datos funciona correctamente
- [ ] Todos los endpoints funcionan
- [ ] Frontend muestra datos correctamente
- [ ] Stock se actualiza automáticamente
- [ ] No hay errores en la consola del navegador
- [ ] Tomcat no muestra errores
- [ ] Documentación está completa
- [ ] Video está en YouTube
- [ ] URLs y credenciales están documentadas

---

## 🎓 FIRMA DE ENTREGA

**Equipo:** _______________________________________________

**Estudiante 1:** __________________ Firma: __________________  
Fecha: __________

**Estudiante 2:** __________________ Firma: __________________  
Fecha: __________

**Docente:** __________________ Firma: __________________  
Fecha: __________

---

**ESTADO GENERAL:** ☐ COMPLETO ☐ EN PROGRESO ☐ INCOMPLETO

**Observaciones finales:**

___________________________________________________________________

___________________________________________________________________

___________________________________________________________________

---

**Última actualización:** Abril 2024  
**Versión:** 1.0
