# Guía Práctica: Reutilizar esta Arquitectura en un Nuevo Proyecto

## 📖 Guía Paso a Paso

Esta guía te ayudará a implementar la misma arquitectura backend en un proyecto nuevo.

---

## 🔧 PASO 1: Preparar Proyecto Maven

### 1.1 Crear estructura
```bash
mkdir mi-proyecto
cd mi-proyecto
mkdir -p src/main/java/com/mycompany/miproyecto
mkdir -p src/main/resources/META-INF
mkdir -p src/main/webapp/WEB-INF
mkdir -p src/main/webapp/{css,js}
```

### 1.2 Crear pom.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.mycompany</groupId>
    <artifactId>MiProyecto</artifactId>
    <version>1.0-SNAPSHOT</version>
    <packaging>war</packaging>

    <name>Mi Proyecto</name>

    <properties>
        <maven.compiler.source>21</maven.compiler.source>
        <maven.compiler.target>21</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>
        <!-- Jakarta EE API -->
        <dependency>
            <groupId>jakarta.platform</groupId>
            <artifactId>jakarta.jakartaee-api</artifactId>
            <version>10.0.0</version>
            <scope>provided</scope>
        </dependency>

        <!-- Jakarta REST (JAX-RS) -->
        <dependency>
            <groupId>jakarta.ws.rs</groupId>
            <artifactId>jakarta.ws.rs-api</artifactId>
            <version>3.1.0</version>
        </dependency>

        <!-- Jersey (JAX-RS Implementation) -->
        <dependency>
            <groupId>org.glassfish.jersey.core</groupId>
            <artifactId>jersey-server</artifactId>
            <version>3.1.1</version>
        </dependency>
        <dependency>
            <groupId>org.glassfish.jersey.containers</groupId>
            <artifactId>jersey-container-servlet</artifactId>
            <version>3.1.1</version>
        </dependency>

        <!-- Jakarta Persistence (JPA) -->
        <dependency>
            <groupId>jakarta.persistence</groupId>
            <artifactId>jakarta.persistence-api</artifactId>
            <version>3.1.0</version>
        </dependency>

        <!-- Hibernate (JPA Implementation) -->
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
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.11.0</version>
                <configuration>
                    <source>21</source>
                    <target>21</target>
                </configuration>
            </plugin>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-war-plugin</artifactId>
                <version>3.4.0</version>
            </plugin>
        </plugins>
    </build>
</project>
```

### 1.3 Compilar
```bash
mvn clean compile
```

---

## 📄 PASO 2: Crear Configuración Base

### 2.1 JpaUtil.java

**Ubicación:** `src/main/java/com/mycompany/miproyecto/util/JpaUtil.java`

```java
package com.mycompany.miproyecto.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class JpaUtil {

    private static final String PERSISTENCE_UNIT_NAME = "miproyectoPU";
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

### 2.2 GenericDAO.java

**Ubicación:** `src/main/java/com/mycompany/miproyecto/DAO/GenericDAO.java`

```java
package com.mycompany.miproyecto.DAO;

import com.mycompany.miproyecto.util.JpaUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import java.util.List;

public abstract class GenericDAO<T, ID> {

    private final Class<T> entityClass;

    public GenericDAO(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    public T create(T entity) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(entity);
            em.getTransaction().commit();
            return entity;
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Error al crear: " + ex.getMessage(), ex);
        } finally {
            em.close();
        }
    }

    public T findById(ID id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.find(entityClass, id);
        } finally {
            em.close();
        }
    }

    public List<T> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Query query = em.createQuery("SELECT e FROM " + entityClass.getSimpleName() + " e");
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public T update(T entity) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            T merged = em.merge(entity);
            em.getTransaction().commit();
            return merged;
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Error al actualizar: " + ex.getMessage(), ex);
        } finally {
            em.close();
        }
    }

    public void delete(ID id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            T entity = em.find(entityClass, id);
            if (entity != null) {
                em.remove(entity);
            }
            em.getTransaction().commit();
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Error al eliminar: " + ex.getMessage(), ex);
        } finally {
            em.close();
        }
    }
}
```

### 2.3 JakartaRestConfiguration.java

**Ubicación:** `src/main/java/com/mycompany/miproyecto/JakartaRestConfiguration.java`

```java
package com.mycompany.miproyecto;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;
import java.util.Set;

@ApplicationPath("/")
public class JakartaRestConfiguration extends Application {

    @Override
    public Set<Class<?>> getClasses() {
        Set<Class<?>> resources = new java.util.HashSet<>();
        addRestResourceClasses(resources);
        return resources;
    }

    private void addRestResourceClasses(Set<Class<?>> resources) {
        // Agregar controllers aquí
        // resources.add(com.mycompany.miproyecto.controller.MiControlador.class);
    }
}
```

### 2.4 persistence.xml

**Ubicación:** `src/main/resources/META-INF/persistence.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<persistence version="3.0"
             xmlns="https://jakarta.ee/xml/ns/persistence"
             xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
             xsi:schemaLocation="https://jakarta.ee/xml/ns/persistence 
             https://jakarta.ee/xml/ns/persistence/persistence_3_0.xsd">
    
    <persistence-unit name="miproyectoPU" transaction-type="RESOURCE_LOCAL">
        
        <provider>org.hibernate.jpa.HibernateJpaProvider</provider>
        
        <!-- Agregar entidades aquí -->
        <!-- <class>com.mycompany.miproyecto.model.entity.MiEntidad</class> -->
        
        <exclude-unlisted-classes>false</exclude-unlisted-classes>
        
        <properties>
            <property name="jakarta.persistence.jdbc.driver" value="com.mysql.cj.jdbc.Driver"/>
            <property name="jakarta.persistence.jdbc.url" value="jdbc:mysql://localhost:3306/miproyecto"/>
            <property name="jakarta.persistence.jdbc.user" value="root"/>
            <property name="jakarta.persistence.jdbc.password" value=""/>
            
            <property name="hibernate.dialect" value="org.hibernate.dialect.MySQLDialect"/>
            <property name="hibernate.show_sql" value="false"/>
            <property name="hibernate.format_sql" value="true"/>
            <property name="hibernate.jdbc.batch_size" value="20"/>
        </properties>
    </persistence-unit>
</persistence>
```

### 2.5 web.xml

**Ubicación:** `src/main/webapp/WEB-INF/web.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<web-app version="4.0"
         xmlns="http://xmlns.jcp.org/xml/ns/javaee"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://xmlns.jcp.org/xml/ns/javaee 
         http://xmlns.jcp.org/xml/ns/javaee/web-app_4_0.xsd">

    <display-name>Mi Proyecto</display-name>
    
    <welcome-file-list>
        <welcome-file>index.html</welcome-file>
    </welcome-file-list>
</web-app>
```

### 2.6 beans.xml

**Ubicación:** `src/main/webapp/WEB-INF/beans.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="https://jakarta.ee/xml/ns/jakartaee"
   xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
   xsi:schemaLocation="https://jakarta.ee/xml/ns/jakartaee 
   https://jakarta.ee/xml/ns/jakartaee/beans_4_0.xsd"
   bean-discovery-mode="all">
</beans>
```

---

## 👤 PASO 3: Crear tu Primera Entidad

### 3.1 Crear Usuario.java

**Ubicación:** `src/main/java/com/mycompany/miproyecto/model/entity/Usuario.java`

```java
package com.mycompany.miproyecto.model.entity;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "usuarios")
public class Usuario implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long idUsuario;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "activo", nullable = false)
    private Boolean activo;

    // Constructores
    public Usuario() {
    }

    public Usuario(String nombre, String email, Boolean activo) {
        this.nombre = nombre;
        this.email = email;
        this.activo = activo;
    }

    // Getters y Setters
    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }
}
```

### 3.2 Registrar en persistence.xml

```xml
<class>com.mycompany.miproyecto.model.entity.Usuario</class>
```

---

## 🔍 PASO 4: Crear DAO Específico

### 4.1 UsuarioDAO.java

**Ubicación:** `src/main/java/com/mycompany/miproyecto/DAO/UsuarioDAO.java`

```java
package com.mycompany.miproyecto.DAO;

import com.mycompany.miproyecto.model.entity.Usuario;
import com.mycompany.miproyecto.util.JpaUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;

public class UsuarioDAO extends GenericDAO<Usuario, Long> {

    public UsuarioDAO() {
        super(Usuario.class);
    }

    /**
     * Buscar usuario por email
     */
    public Usuario findByEmail(String email) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Query query = em.createQuery("SELECT u FROM Usuario u WHERE u.email = :email");
            query.setParameter("email", email);
            try {
                return (Usuario) query.getSingleResult();
            } catch (Exception ex) {
                return null;
            }
        } finally {
            em.close();
        }
    }

    /**
     * Buscar usuarios activos
     */
    public java.util.List<Usuario> findActivos() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Query query = em.createQuery("SELECT u FROM Usuario u WHERE u.activo = true");
            return query.getResultList();
        } finally {
            em.close();
        }
    }
}
```

---

## 💼 PASO 5: Crear Service

### 5.1 UsuarioService.java

**Ubicación:** `src/main/java/com/mycompany/miproyecto/service/UsuarioService.java`

```java
package com.mycompany.miproyecto.service;

import com.mycompany.miproyecto.DAO.UsuarioDAO;
import com.mycompany.miproyecto.model.entity.Usuario;
import java.util.List;

public class UsuarioService {

    private final UsuarioDAO dao = new UsuarioDAO();

    /**
     * Crear nuevo usuario
     */
    public Usuario crear(String nombre, String email) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Email inválido");
        }
        
        // Verificar que el email no existe
        if (dao.findByEmail(email) != null) {
            throw new IllegalArgumentException("El email ya está registrado");
        }

        Usuario usuario = new Usuario(nombre, email, true);
        return dao.create(usuario);
    }

    /**
     * Obtener usuario por ID
     */
    public Usuario obtener(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID inválido");
        }
        return dao.findById(id);
    }

    /**
     * Obtener todos
     */
    public List<Usuario> obtenerTodos() {
        return dao.findAll();
    }

    /**
     * Obtener usuario por email
     */
    public Usuario obtenerPorEmail(String email) {
        return dao.findByEmail(email);
    }

    /**
     * Obtener usuarios activos
     */
    public List<Usuario> obtenerActivos() {
        return dao.findActivos();
    }

    /**
     * Actualizar usuario
     */
    public Usuario actualizar(Long id, String nombre, String email) {
        Usuario usuario = dao.findById(id);
        if (usuario == null) {
            throw new IllegalArgumentException("Usuario no encontrado");
        }

        usuario.setNombre(nombre);
        usuario.setEmail(email);
        return dao.update(usuario);
    }

    /**
     * Eliminar usuario
     */
    public void eliminar(Long id) {
        dao.delete(id);
    }
}
```

---

## 🔌 PASO 6: Crear Controller REST

### 6.1 UsuarioController.java

**Ubicación:** `src/main/java/com/mycompany/miproyecto/controller/UsuarioController.java`

```java
package com.mycompany.miproyecto.controller;

import com.mycompany.miproyecto.model.entity.Usuario;
import com.mycompany.miproyecto.service.UsuarioService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/usuarios")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UsuarioController {

    private final UsuarioService service = new UsuarioService();

    @GET
    public Response obtenerTodos() {
        try {
            List<Usuario> usuarios = service.obtenerTodos();
            return Response.ok(usuarios).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error: " + ex.getMessage()).build();
        }
    }

    @GET
    @Path("{id}")
    public Response obtenerPorId(@PathParam("id") Long id) {
        try {
            Usuario usuario = service.obtener(id);
            if (usuario == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("Usuario no encontrado").build();
            }
            return Response.ok(usuario).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Error: " + ex.getMessage()).build();
        }
    }

    @GET
    @Path("email/{email}")
    public Response obtenerPorEmail(@PathParam("email") String email) {
        try {
            Usuario usuario = service.obtenerPorEmail(email);
            if (usuario == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("Usuario no encontrado").build();
            }
            return Response.ok(usuario).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error: " + ex.getMessage()).build();
        }
    }

    @GET
    @Path("activos")
    public Response obtenerActivos() {
        try {
            List<Usuario> usuarios = service.obtenerActivos();
            return Response.ok(usuarios).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error: " + ex.getMessage()).build();
        }
    }

    @POST
    public Response crear(Usuario usuario) {
        try {
            Usuario creado = service.crear(usuario.getNombre(), usuario.getEmail());
            return Response.status(Response.Status.CREATED)
                    .entity(creado).build();
        } catch (IllegalArgumentException ex) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Validación: " + ex.getMessage()).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error: " + ex.getMessage()).build();
        }
    }

    @PUT
    @Path("{id}")
    public Response actualizar(@PathParam("id") Long id, Usuario usuario) {
        try {
            Usuario actualizado = service.actualizar(id, usuario.getNombre(), usuario.getEmail());
            return Response.ok(actualizado).build();
        } catch (IllegalArgumentException ex) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Error: " + ex.getMessage()).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error: " + ex.getMessage()).build();
        }
    }

    @DELETE
    @Path("{id}")
    public Response eliminar(@PathParam("id") Long id) {
        try {
            service.eliminar(id);
            return Response.noContent().build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error: " + ex.getMessage()).build();
        }
    }
}
```

---

## 📝 PASO 7: Registrar en Configuración

### 7.1 Actualizar JakartaRestConfiguration.java

```java
private void addRestResourceClasses(Set<Class<?>> resources) {
    resources.add(com.mycompany.miproyecto.controller.UsuarioController.class);
}
```

---

## 🗄️ PASO 8: Preparar Base de Datos

### 8.1 Crear BD

```sql
CREATE DATABASE IF NOT EXISTS miproyecto;
USE miproyecto;

CREATE TABLE usuarios (
    id_usuario BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    activo BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

---

## 🚀 PASO 9: Compilar y Ejecutar

### 9.1 Compilar
```bash
mvn clean compile
```

### 9.2 Empaquetar
```bash
mvn package
```

### 9.3 Desplegar en Tomcat
```bash
# Copiar target/MiProyecto-1.0-SNAPSHOT.war a TOMCAT_HOME/webapps/
```

### 9.4 Probar Endpoints

```bash
# Obtener todos
curl http://localhost:8080/MiProyecto-1.0-SNAPSHOT/usuarios

# Crear usuario
curl -X POST http://localhost:8080/MiProyecto-1.0-SNAPSHOT/usuarios \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Juan","email":"juan@example.com"}'

# Obtener por ID
curl http://localhost:8080/MiProyecto-1.0-SNAPSHOT/usuarios/1

# Obtener activos
curl http://localhost:8080/MiProyecto-1.0-SNAPSHOT/usuarios/activos

# Actualizar
curl -X PUT http://localhost:8080/MiProyecto-1.0-SNAPSHOT/usuarios/1 \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Juan Pérez","email":"juan.perez@example.com"}'

# Eliminar
curl -X DELETE http://localhost:8080/MiProyecto-1.0-SNAPSHOT/usuarios/1
```

---

## ✅ Checklist Final

- [ ] Crear pom.xml con dependencias
- [ ] Crear JpaUtil.java
- [ ] Crear GenericDAO.java
- [ ] Crear JakartaRestConfiguration.java
- [ ] Crear persistence.xml
- [ ] Crear web.xml
- [ ] Crear beans.xml
- [ ] Crear entidad (Usuario.java)
- [ ] Crear DAO específico (UsuarioDAO.java)
- [ ] Crear Service (UsuarioService.java)
- [ ] Crear Controller REST (UsuarioController.java)
- [ ] Registrar Controller en JakartaRestConfiguration
- [ ] Registrar entidad en persistence.xml
- [ ] Crear BD en MySQL
- [ ] Compilar con Maven
- [ ] Desplegar en Tomcat
- [ ] Probar endpoints

---

## 🎓 Próximos Pasos

1. **Agregar más entidades** - Repetir Pasos 3-7
2. **Definir relaciones** - Agregar @ManyToOne, @OneToMany
3. **Agregar validaciones** - Bean Validation
4. **Implementar seguridad** - JWT
5. **Agregar logging** - SLF4J

---

**¡Listo! Tu nuevo proyecto está estructurado con la arquitectura probada y documentada.**
