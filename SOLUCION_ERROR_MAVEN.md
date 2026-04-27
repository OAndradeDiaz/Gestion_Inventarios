# 🔧 SOLUCIÓN: Error de Dependencias en Maven

## ❌ PROBLEMA ENCONTRADO

Maven no podía descargar dos dependencias:
- ❌ `com.mysql:mysql-connector-java:8.0.33` (OBSOLETA)
- ❌ `org.eclipse.parso:0.12.5` (NO EXISTE)

## ✅ SOLUCIÓN APLICADA

He corregido el `pom.xml`:

1. **Cambié:** `mysql-connector-java:8.0.33` 
   **Por:** `mysql-connector-j:8.2.0` (versión moderna y correcta)

2. **Eliminé:** `org.eclipse.parso` (dependencia innecesaria que causaba error)

---

## 🚀 PASOS PARA RESOLVER (HAZLO AHORA)

### **OPCIÓN 1: DESDE NETBEANS (MÁS FÁCIL)**

1. En NetBeans, abre el terminal (View → IDE Tools → Terminal)
   O abre PowerShell manualmente

2. Navega al proyecto:
   ```powershell
   cd C:\Users\EQUIPO\Documents\NetBeansProjects\GestionInventarios
   ```

3. Limpia la caché de Maven (IMPORTANTE):
   ```powershell
   mvn clean -U
   ```
   El `-U` fuerza actualizar las dependencias

4. Compila nuevamente:
   ```powershell
   mvn install
   ```
   Debe decir: `BUILD SUCCESS`

5. En NetBeans: Clean → Build

6. Ejecuta con F6

---

### **OPCIÓN 2: DESDE POWERSHELL (MANUAL)**

```powershell
# 1. Navega al proyecto
cd C:\Users\EQUIPO\Documents\NetBeansProjects\GestionInventarios

# 2. Limpia la caché local de Maven (recomendado)
rmdir %USERPROFILE%\.m2\repository /s /q

# 3. Compila con actualización forzada
mvn clean install -U

# Resultado esperado:
# [INFO] BUILD SUCCESS
```

**IMPORTANTE:** El paso 2 elimina toda la caché de Maven local. La primera vez descargará TODAS las dependencias (puede tardar 2-5 minutos).

---

### **OPCIÓN 3: SI SIGUE SIN FUNCIONAR**

```powershell
cd C:\Users\EQUIPO\Documents\NetBeansProjects\GestionInventarios

# Limpia absolutamente todo
mvn clean

# Fuerza actualizar todas las dependencias
mvn install -U -X

# El -X proporciona debug info si hay errores
```

---

## ✅ VERIFICACIÓN

Una vez que compile exitosamente, debes ver:

```
[INFO] Building war: C:\Users\EQUIPO\Documents\NetBeansProjects\GestionInventarios\target\GestionInventarios.war
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time: 30.456 s
[INFO] Finished at: 2026-04-26T12:34:56+02:00
```

Si ves `BUILD SUCCESS`, ¡está resuelto!

---

## 📊 CAMBIOS REALIZADOS EN pom.xml

### ANTES (❌ Incorrecto)
```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-java</artifactId>
    <version>8.0.33</version>
</dependency>

<dependency>
    <groupId>org.eclipse.parso</groupId>
    <artifactId>org.eclipse.parso</artifactId>
    <version>0.12.5</version>
</dependency>
```

### DESPUÉS (✅ Correcto)
```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>8.2.0</version>
</dependency>

<!-- org.eclipse.parso ELIMINADO (no es necesario) -->
```

---

## 🎯 PRÓXIMOS PASOS

1. **Ejecuta:** `mvn clean install -U` en PowerShell
2. **Espera:** Que descargue todas las dependencias (2-5 min)
3. **Verifica:** `BUILD SUCCESS`
4. **En NetBeans:** Clean → Build → Run (F6)
5. **Accede:** http://localhost:8080/GestionInventarios/

---

## 📝 NOTAS

- `mysql-connector-j` es la versión **nueva y oficial** de MySQL para Java
- La versión antigua `mysql-connector-java` fue discontinuada
- Eliminé `org.eclipse.parso` porque no era necesaria (causaba conflicto)
- Las otras dependencias JSON (yasson, jakarta.json) están correctas

---

## 💡 SI TIENES DUDAS

- **¿Cuánto tiempo tarda?** 2-5 minutos la primera vez
- **¿Necesito internet?** Sí, para descargar las dependencias
- **¿Qué si el puerto 8080 está ocupado?** `taskkill /PID <pid> /F`
- **¿Qué si Maven no se instala?** Instálalo desde: https://maven.apache.org/download.cgi

---

**¡A por ello! 🚀**
