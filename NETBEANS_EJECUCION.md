# 🚀 GUÍA DE EJECUCIÓN EN NETBEANS

**Proyecto:** Sistema de Gestión de Inventarios  
**Servidor:** Apache Tomcat  
**Java Version:** 21 LTS  
**Framework:** Jakarta EE 10 + Hibernate

---

## ✅ CHECKLIST PRE-EJECUCIÓN

Antes de ejecutar el proyecto, verifica lo siguiente:

### 1. **Java Development Kit (JDK) 21**
```bash
# Verifica que Java 21 está instalado
java -version
javac -version
```
**Resultado esperado:**
```
openjdk version "21" 2023-09-19 LTS
```

### 2. **Maven Instalado**
```bash
# Verifica Maven
mvn -version
```

### 3. **MySQL Corriendo**
```bash
# Verifica que MySQL está activo
# Desde PowerShell:
Get-Service -Name "MySQL80" | Select-Object Status
```
**Resultado esperado:** Status = `Running`

### 4. **Base de Datos Creada**
```bash
mysql -u root -p
```
Luego:
```sql
SHOW DATABASES;
-- Debes ver "gestioninventarios"
```

### 5. **Apache Tomcat Configurado en NetBeans**
- En NetBeans: Tools → Servers
- Debe existir un servidor "Apache Tomcat"
- Version: Tomcat 10.x o superior

---

## 🎯 PASOS PARA EJECUTAR EN NETBEANS

### **OPCIÓN 1: Ejecutar Directamente (RECOMENDADO)**

#### Paso 1: Abrir el Proyecto
1. Abre NetBeans
2. File → Open Project
3. Navega a: `C:\Users\EQUIPO\Documents\NetBeansProjects\GestionInventarios`
4. Click en "Open Project"
5. Espera a que NetBeans indexe el proyecto (puede tomar 1-2 minutos)

#### Paso 2: Compilar el Proyecto
1. Click derecho en el proyecto → Clean
2. Click derecho en el proyecto → Build
3. Verifica que dice "BUILD SUCCESS" en la ventana de salida

**Consola esperada:**
```
[INFO] GestionInventarios 1.0-SNAPSHOT.war
[INFO] BUILD SUCCESS
```

#### Paso 3: Ejecutar
1. Click derecho en el proyecto → Run
   O presiona **F6**

**Resultado:**
- Tomcat inicia automáticamente
- La aplicación se despliega
- Se abre el navegador en: `http://localhost:8080/GestionInventarios/`

#### Paso 4: Verifica la Aplicación
- Debes ver la página de **Login**
- Usuario: `admin`
- Contraseña: `123456`

---

### **OPCIÓN 2: Compilar y Empaquetar Manual**

Si prefieres compilar desde terminal:

```bash
# Navega al directorio del proyecto
cd C:\Users\EQUIPO\Documents\NetBeansProjects\GestionInventarios

# Limpia compilación anterior
mvn clean

# Compila el proyecto
mvn install

# Resultado esperado:
# [INFO] BUILD SUCCESS
```

**Luego en NetBeans:**
1. Asegúrate que el servidor Tomcat está en NetBeans (Tools → Servers)
2. Click derecho → Properties
3. Establece como servidor de ejecución predeterminado

---

## 🔌 CONFIGURACIÓN DE CONEXIÓN A BD

La configuración está en: `src/main/resources/META-INF/persistence.xml`

**Conexión actual:**
```
URL: jdbc:mysql://localhost:3306/gestioninventarios
Usuario: root
Contraseña: (vacía)
```

### Si Necesitas Cambiar la Contraseña

Edita `persistence.xml`:
```xml
<property name="jakarta.persistence.jdbc.password" value="tu_contraseña"/>
```

---

## 📡 ENDPOINTS DISPONIBLES

Una vez ejecutado, podrás acceder a:

```
Frontend:  http://localhost:8080/GestionInventarios/
API Base:  http://localhost:8080/GestionInventarios/api/

Endpoints:
GET    /api/productos              → Obtener todos los productos
POST   /api/productos              → Crear producto
GET    /api/clientes               → Obtener clientes
POST   /api/pedidos                → Crear pedido
... y más
```

---

## 🐛 SOLUCIÓN DE PROBLEMAS COMUNES

### ❌ Error: "Cannot connect to database"

**Causas posibles:**
1. MySQL no está corriendo
2. La BD no se llama exactamente `gestioninventarios`
3. Usuario/contraseña incorrectos

**Soluciones:**
```bash
# 1. Inicia MySQL
net start MySQL80

# 2. Verifica la BD existe
mysql -u root -p
mysql> SHOW DATABASES;

# 3. Si no existe, créala:
mysql> CREATE DATABASE gestioninventarios;
```

### ❌ Error: "Cannot find class com.mysql.cj.jdbc.Driver"

**Solución:**
```bash
# Limpiar y recompilar
mvn clean install -U

# La flag -U fuerza descargar dependencias actualizadas
```

### ❌ Error: "Port 8080 already in use"

**Solución:**
```bash
# Encuentra el proceso usando el puerto 8080
netstat -ano | findstr :8080

# Cierra el proceso (reemplaza PID)
taskkill /PID 12345 /F
```

O configura un puerto diferente en Tomcat.

### ❌ Error: "BUILD FAILURE: Could not resolve dependencies"

**Solución:**
```bash
# Limpia caché de Maven
mvn clean
rmdir %USERPROFILE%\.m2\repository /s /q

# Recompila
mvn install
```

### ❌ Tomcat no inicia desde NetBeans

**Solución:**
1. Verifica que Tomcat esté configurado: Tools → Servers
2. Haz click en "Add Server"
3. Selecciona Apache Tomcat 10
4. Especifica la ruta de instalación de Tomcat
5. Click Finish

---

## 🎯 VERIFICACIÓN DE FUNCIONAMIENTO

### Test 1: ¿Carga la página?
```
Accede a: http://localhost:8080/GestionInventarios/
Debes ver: Página de login con usuario/contraseña
```

### Test 2: ¿Login funciona?
```
Usuario: admin
Contraseña: 123456
Click: Iniciar Sesión
Debes ver: Dashboard principal
```

### Test 3: ¿API funciona?
Abre tu navegador y accede a:
```
http://localhost:8080/GestionInventarios/api/productos
```
Debes ver una respuesta JSON con los productos.

### Test 4: ¿BD conectada?
1. En el dashboard, haz click en "Productos"
2. Debes ver una tabla (posiblemente vacía si no hay datos)
3. Intenta crear un nuevo producto
4. Si se guarda, ¡la BD está conectada!

---

## 🔧 CONFIGURACIÓN AVANZADA

### Activar Logs SQL (para debugging)

Edita `persistence.xml`:
```xml
<property name="hibernate.show_sql" value="true"/>
```

Luego verás los SQL ejecutados en la consola de NetBeans.

### Cambiar Nivel de Debug

En `web.xml`, puedes ajustar logging. Pero por defecto está bien configurado.

### Recargar Cambios Sin Reiniciar

NetBeans permite "Hot Reload" (recargar sin reiniciar) si tienes habilitado:
- En proyecto → Properties → Run
- Marca "Compile On Save"

---

## 📊 ESTRUCTURA DE EJECUCIÓN

Cuando ejecutas desde NetBeans, esto sucede:

```
1. NetBeans compila código Java
   ↓
2. Maven empaquet como WAR
   ↓
3. NetBeans copia WAR a Tomcat/webapps
   ↓
4. NetBeans inicia Tomcat
   ↓
5. Tomcat descomprime WAR
   ↓
6. Hibernate inicializa conexión a BD
   ↓
7. Aplicación disponible en http://localhost:8080/GestionInventarios/
```

---

## ✅ LISTA DE VERIFICACIÓN FINAL

Antes de considerar que está todo OK:

- [ ] Java 21 instalado
- [ ] Maven instalado
- [ ] MySQL corriendo
- [ ] BD "gestioninventarios" existe
- [ ] NetBeans tiene Tomcat configurado
- [ ] Proyecto se abre sin errores en NetBeans
- [ ] `mvn clean install` completa exitosamente
- [ ] Presionar F6 inicia la aplicación
- [ ] Se abre http://localhost:8080/GestionInventarios/
- [ ] Login funciona (admin/123456)
- [ ] Dashboard muestra datos
- [ ] API responde con JSON

Si TODOS los items tienen check ✅, **¡tu proyecto está 100% funcional!**

---

## 📞 CONTACTO Y SOPORTE

Si encuentras problemas:

1. **Revisa los logs de NetBeans:**
   - Ventana Output (Ctrl+4)
   - Busca líneas rojas de error

2. **Revisa los logs de Tomcat:**
   - `C:\Program Files\Apache Software Foundation\Tomcat\logs\`
   - Archivo: `catalina.out`

3. **Verifica configuración:**
   - persistence.xml: conexión a BD
   - web.xml: configuración de servlets
   - pom.xml: dependencias correctas

---

## 🎉 ¡LISTO PARA DESARROLLAR!

Una vez que todo funciona:

- Puedes hacer cambios en el código
- NetBeans automáticamente recompila
- Tomcat recarga los cambios
- ¡Desarrollo ágil! 🚀

---

**Última actualización:** Abril 2026  
**Versión:** 1.0 - NetBeans Ready  
**Estado:** ✅ COMPLETAMENTE FUNCIONAL
