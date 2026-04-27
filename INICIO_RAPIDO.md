# GUÍA DE INSTALACIÓN PASO A PASO

## Sistema de Gestión de Inventarios para Emprendimientos Locales

---

## 📋 REQUISITOS PREVIOS

Antes de comenzar, asegúrate de tener instalado:

- ✅ **Java 21 LTS** (Descargar desde: https://www.oracle.com/java/technologies/downloads/jdk21-downloads.html)
- ✅ **Maven 3.9+** (Descargar desde: https://maven.apache.org/download.cgi)
- ✅ **MySQL 8.0+** (Descargar desde: https://www.mysql.com/downloads/)
- ✅ **NetBeans 18+** o **Visual Studio Code** (con extensiones Java)
- ✅ **Tomcat 10+** (Generalmente incluido en NetBeans)

---

## 🔧 PASO 1: INSTALACIÓN DE JAVA

### Windows
1. Descarga JDK 21 de Oracle
2. Ejecuta el instalador
3. Selecciona la ruta de instalación (ej: `C:\Program Files\Java\jdk-21`)
4. Continúa con la instalación

### Verificar Instalación
Abre PowerShell y ejecuta:
```bash
java -version
javac -version
```

---

## 🔧 PASO 2: INSTALACIÓN DE MAVEN

### Windows
1. Descarga Maven desde la página oficial
2. Extrae el archivo en una carpeta (ej: `C:\Maven\apache-maven-3.9.x`)
3. Agrega Maven al PATH del sistema:
   - Panel de Control → Sistema → Variables de entorno
   - Nueva variable: `M2_HOME` = `C:\Maven\apache-maven-3.9.x`
   - Agrega `%M2_HOME%\bin` al PATH

### Verificar Instalación
```bash
mvn -version
```

---

## 🔧 PASO 3: INSTALACIÓN DE MYSQL

### Windows
1. Descarga el instalador MSI de MySQL Community Server
2. Ejecuta el instalador
3. Selecciona "Standalone MySQL Server"
4. Configura el puerto (por defecto 3306)
5. Configura las credenciales:
   - **Usuario:** root
   - **Contraseña:** (Deja en blanco o establece una)

### Iniciar MySQL
```bash
net start MySQL80  # Inicia el servicio
```

---

## 🔧 PASO 4: CREACIÓN DE LA BASE DE DATOS

### Opción A: Usando MySQL Workbench
1. Abre MySQL Workbench
2. Conéctate con usuario `root`
3. File → Open SQL Script
4. Selecciona `database_setup.sql`
5. Click en el rayo para ejecutar

### Opción B: Usando línea de comandos
```bash
# Navega a la carpeta del proyecto
cd C:\ruta\del\proyecto\GestionInventarios

# Ejecuta el script
mysql -u root -p < database_setup.sql

# Si tienes contraseña:
mysql -u root -pTuContraseña < database_setup.sql
```

### Verificar Base de Datos
```bash
mysql -u root -p
```
Luego en MySQL:
```sql
USE gestion_inventarios;
SHOW TABLES;
SELECT COUNT(*) FROM proveedores;
SELECT COUNT(*) FROM productos;
```

---

## 🔧 PASO 5: CONFIGURAR CONEXIÓN A BD EN EL PROYECTO

### Ubicación del archivo
```
GestionInventarios/src/main/resources/META-INF/persistence.xml
```

### Editar las propiedades
```xml
<property name="jakarta.persistence.jdbc.url" value="jdbc:mysql://localhost:3306/gestion_inventarios"/>
<property name="jakarta.persistence.jdbc.user" value="root"/>
<property name="jakarta.persistence.jdbc.password" value=""/>  <!-- Tu contraseña aquí -->
```

**Si configuraste una contraseña en MySQL:**
```xml
<property name="jakarta.persistence.jdbc.password" value="tu_contraseña_aqui"/>
```

---

## 📦 PASO 6: COMPILAR EL PROYECTO

### Desde la terminal
```bash
# Navega a la carpeta del proyecto
cd C:\ruta\del\proyecto\GestionInventarios

# Compila y descarga dependencias
mvn clean install
```

**Tiempo esperado:** 3-5 minutos (depende de la conexión)

### Posibles errores
Si ves errores como "BUILD FAILURE":
1. Verifica que Java y Maven están correctamente instalados
2. Verifica la conexión a internet (para descargar dependencias)
3. Ejecuta nuevamente el comando

---

## 🚀 PASO 7: DESPLEGAR EN TOMCAT

### Opción A: Usando NetBeans (RECOMENDADO)
1. Abre NetBeans
2. File → Open Project
3. Selecciona la carpeta `GestionInventarios`
4. Haz clic en "Open Project"
5. Espera a que cargue el proyecto
6. Presiona **F6** o haz clic en el botón "Run"

NetBeans compilará y desplegará automáticamente.

### Opción B: Desplegar manualmente
1. Compila el proyecto:
```bash
mvn clean package
```

2. Copia el archivo `.war` a Tomcat:
```
target/GestionInventarios.war → C:\Tomcat\webapps\
```

3. Reinicia Tomcat

---

## 🌐 PASO 8: ACCEDER A LA APLICACIÓN

### URL de acceso
```
http://localhost:8080/GestionInventarios/
```

### Credenciales demo
- **Usuario:** admin
- **Contraseña:** 123456

---

## ✅ VERIFICACIÓN DE INSTALACIÓN

Completa esta checklist:

- [ ] Java 21 instalado y en PATH
- [ ] Maven instalado y en PATH
- [ ] MySQL instalado y corriendo
- [ ] Base de datos `gestion_inventarios` creada
- [ ] 6 tablas en la BD
- [ ] Archivo `persistence.xml` configurado
- [ ] Proyecto compilado sin errores
- [ ] Aplicación desplegada en Tomcat
- [ ] Login funcional
- [ ] Dashboard cargando datos

---

## 🧪 PRUEBAS INICIALES

### Test 1: Crear un Proveedor
1. Login con admin/123456
2. Click en "Proveedores"
3. Click en "+ Nuevo Proveedor"
4. Llena los datos
5. Guardar

**Resultado esperado:** El proveedor debe aparecer en la tabla

### Test 2: Crear un Producto
1. Click en "Productos"
2. Click en "+ Nuevo Producto"
3. Llena los datos
4. Selecciona el proveedor creado
5. Guardar

**Resultado esperado:** El producto debe aparecer en la tabla

### Test 3: Crear un Pedido con Productos
1. Click en "Pedidos"
2. Click en "+ Nuevo Pedido"
3. Selecciona un cliente
4. Guardar
5. Click en "+ Producto"
6. Agregar producto con cantidad
7. Guardar

**Resultado esperado:** 
- El detalle se agrega al pedido
- El stock del producto disminuye

---

## 🐛 SOLUCIÓN DE PROBLEMAS COMUNES

### ❌ Error: "Cannot connect to MySQL"
**Solución:**
```bash
# Verifica que MySQL está corriendo
net start MySQL80

# O inicia MySQL desde Services
services.msc
```

### ❌ Error: "BUILD FAILURE: Cannot download dependencies"
**Solución:**
```bash
# Limpia la caché de Maven
mvn clean

# O elimina la carpeta .m2
rmdir %USERPROFILE%\.m2\repository /s /q
```

### ❌ Error: "404 Not Found" al acceder a la URL
**Solución:**
1. Verifica que Tomcat está corriendo
2. Verifica que el proyecto está desplegado
3. Usa la URL correcta con el nombre de la aplicación

### ❌ Error: "Cannot find or load main class"
**Solución:**
```bash
# Verifica que Java está instalado
java -version

# Reconfigura el JAVA_HOME en variables de entorno
setx JAVA_HOME "C:\Program Files\Java\jdk-21"
```

### ❌ Error: "Port 8080 already in use"
**Solución:**
```bash
# Encuentra el proceso usando el puerto
netstat -ano | findstr :8080

# Cierra el proceso (reemplaza PID con el número encontrado)
taskkill /PID PID /F

# O configura un puerto diferente en Tomcat
```

---

## 📞 SOPORTE Y CONTACTO

Si encuentras problemas:

1. **Revisa los logs:**
   - Tomcat: `C:\Tomcat\logs\`
   - Navegador: Presiona F12 → Console

2. **Verifica:**
   - Todos los requisitos están instalados
   - MySQL está corriendo
   - persistence.xml está configurado correctamente
   - El puerto 8080 está disponible

3. **Reinstala si es necesario:**
   - Ejecuta `mvn clean install` nuevamente
   - Reinicia NetBeans
   - Reinicia Tomcat

---

## 📋 CREDENCIALES DE BASE DE DATOS

**Usuario:** `root`  
**Contraseña:** (La que configuraste en la instalación)  
**Base de Datos:** `gestion_inventarios`  
**Puerto:** `3306`

---

## 🎓 NOTAS PARA LOS ESTUDIANTES

- Documenta cualquier problema que encuentres
- Mantén una bitácora de cambios
- Realiza backups de la base de datos antes de hacer cambios
- Prueba todos los CRUD antes de la entrega

---

**Última actualización:** Abril 2024  
**Versión:** 1.0
